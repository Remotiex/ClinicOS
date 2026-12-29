package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.BookingLine;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.enumeration.ActorKind;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import com.remotiex.clinicos.domain.enumeration.LedgerAccountType;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.TransactionKind;
import com.remotiex.clinicos.repository.ex.BookingLineRepositoryEx;
import com.remotiex.clinicos.repository.ex.BookingRepositoryEx;
import com.remotiex.clinicos.repository.ex.LedgerEntryRepositoryEx;
import com.remotiex.clinicos.repository.ex.PaymentRepositoryEx;
import com.remotiex.clinicos.service.ex.dto.BillSummaryDtoEx;
import com.remotiex.clinicos.service.ex.dto.BookingDtoEx;
import com.remotiex.clinicos.service.ex.mapper.OpsMapperEx;
import com.remotiex.clinicos.service.ex.util.BookingStateMachineEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.AddBookingLineVM;
import java.math.BigDecimal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Checkout: {@code SERVED → DONE}.
 *
 * <p><b>A walkout still closes.</b> If the patient leaves without settling, the visit does NOT get stuck
 * in the queue — it goes to DONE and the unpaid remainder is posted as a RECEIVABLE against the patient
 * (PATIENT_CREDIT debit), so it shows up as debt on their profile and in the day-close, not as a stuck
 * queue row. The revenue is still recognised and split, because the doctor did the work.
 */
@Service
@Transactional
public class CheckoutServiceEx {

    private static final MemberRole[] DESK = { MemberRole.OWNER, MemberRole.RECEPTIONIST };

    private final TenantContextEx tenant;
    private final BookingRepositoryEx bookingRepositoryEx;
    private final PaymentRepositoryEx paymentRepositoryEx;
    private final BillingServiceEx billing;
    private final PaymentServiceEx payments;
    private final LedgerAccountProvisionerEx accounts;
    private final BookingEventRecorderEx events;
    private final LedgerEntryRepositoryEx entryRepositoryEx;
    private final BookingLineRepositoryEx bookingLineRepositoryEx;

    public CheckoutServiceEx(
        TenantContextEx tenant,
        BookingRepositoryEx bookingRepositoryEx,
        PaymentRepositoryEx paymentRepositoryEx,
        BillingServiceEx billing,
        PaymentServiceEx payments,
        LedgerAccountProvisionerEx accounts,
        BookingEventRecorderEx events,
        LedgerEntryRepositoryEx entryRepositoryEx,
        BookingLineRepositoryEx bookingLineRepositoryEx
    ) {
        this.tenant = tenant;
        this.bookingRepositoryEx = bookingRepositoryEx;
        this.paymentRepositoryEx = paymentRepositoryEx;
        this.billing = billing;
        this.payments = payments;
        this.accounts = accounts;
        this.events = events;
        this.entryRepositoryEx = entryRepositoryEx;
        this.bookingLineRepositoryEx = bookingLineRepositoryEx;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED) // Reads after the lock must see what the last holder saved.
    public BookingDtoEx checkout(Long clinicId, Long bookingId) {
        ClinicMember actor = tenant.requireMember(clinicId, DESK);
        Booking booking = bookingRepositoryEx
            .findOneForBilling(bookingId, clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));

        BookingState from = booking.getState();
        BookingStateMachineEx.assertTransition(from, BookingState.DONE);

        BigDecimal due = billing.totalDue(bookingId);
        BigDecimal paid = paymentRepositoryEx.totalPaidForBooking(bookingId);
        BigDecimal balance = due.subtract(paid);

        if (balance.compareTo(BigDecimal.ZERO) > 0) {
            // Closed with money owed: recognise the revenue + the doctor's share, and book the
            // remainder as a receivable on the patient rather than pretending cash arrived.
            postDebt(booking, balance, actor);
        }

        booking.setState(BookingState.DONE);
        bookingRepositoryEx.save(booking);
        events.record(
            booking,
            from,
            BookingState.DONE,
            ActorKind.USER,
            actor.getUserProfile(),
            balance.compareTo(BigDecimal.ZERO) > 0 ? "checkout with balance due " + balance : "checkout"
        );
        return OpsMapperEx.from(booking);
    }

    /**
     * Something was done but not billed before the visit was closed. The visit stays closed: the service goes on the
     * bill and its amount is posted by itself, as money the patient owes, which the next payment pays off.
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public BillSummaryDtoEx addAfterDone(Long clinicId, Long bookingId, AddBookingLineVM vm) {
        ClinicMember actor = tenant.requireMember(clinicId, DESK);
        Booking booking = bookingRepositoryEx
            .findOneForBilling(bookingId, clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
        if (booking.getState() != BookingState.DONE) {
            throw new BadRequestAlertException("Only a finished visit needs this", "bookingLine", "visitnotdone");
        }
        if (vm.getClientId() != null && bookingLineRepositoryEx.findOneByClientId(vm.getClientId()).isPresent()) {
            return billing.summary(clinicId, bookingId);
        }
        BookingLine line = billing.addFromPriceList(booking, vm, actor, "ADD_AFTER_DONE");
        // An overpaid visit already has part of this amount in the ledger.
        BigDecimal unposted = billing.totalDue(bookingId).subtract(posted(clinicId, bookingId));
        BigDecimal net = line.getPriceAtTime().subtract(line.getDiscount());
        BigDecimal amount = unposted.min(net);
        if (amount.signum() > 0) {
            postDebt(booking, amount, actor);
        }
        return billing.summary(clinicId, bookingId);
    }

    /** What the ledger has shared between the clinic and the doctor for this visit so far. */
    private BigDecimal posted(Long clinicId, Long bookingId) {
        return entryRepositoryEx
            .balanceForBooking(clinicId, bookingId, LedgerAccountType.DOCTOR_PAYABLE)
            .add(entryRepositoryEx.balanceForBooking(clinicId, bookingId, LedgerAccountType.CLINIC_REVENUE))
            .negate();
    }

    private void postDebt(Booking booking, BigDecimal amount, ClinicMember actor) {
        payments.postAllocation(
            booking.getClinic(),
            booking,
            payments.splitFor(booking.getClinic().getId(), booking, amount),
            accounts.patientAccount(booking.getClinic(), LedgerAccountType.PATIENT_CREDIT, booking.getAccount()),
            amount,
            TransactionKind.VISIT_PAYMENT,
            actor.getUserProfile(),
            null,
            null
        );
    }
}
