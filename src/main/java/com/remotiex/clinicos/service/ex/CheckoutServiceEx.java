package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.enumeration.ActorKind;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import com.remotiex.clinicos.domain.enumeration.LedgerAccountType;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.TransactionKind;
import com.remotiex.clinicos.repository.ex.BookingRepositoryEx;
import com.remotiex.clinicos.repository.ex.PaymentRepositoryEx;
import com.remotiex.clinicos.repository.search.BookingSearchRepository;
import com.remotiex.clinicos.service.ex.dto.BookingDtoEx;
import com.remotiex.clinicos.service.ex.mapper.OpsMapperEx;
import com.remotiex.clinicos.service.ex.util.BookingStateMachineEx;
import java.math.BigDecimal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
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
    private final BookingSearchRepository bookingSearchRepository;
    private final AfterCommitExecutorEx afterCommit;

    public CheckoutServiceEx(
        TenantContextEx tenant,
        BookingRepositoryEx bookingRepositoryEx,
        PaymentRepositoryEx paymentRepositoryEx,
        BillingServiceEx billing,
        PaymentServiceEx payments,
        LedgerAccountProvisionerEx accounts,
        BookingEventRecorderEx events,
        BookingSearchRepository bookingSearchRepository,
        AfterCommitExecutorEx afterCommit
    ) {
        this.tenant = tenant;
        this.bookingRepositoryEx = bookingRepositoryEx;
        this.paymentRepositoryEx = paymentRepositoryEx;
        this.billing = billing;
        this.payments = payments;
        this.accounts = accounts;
        this.events = events;
        this.bookingSearchRepository = bookingSearchRepository;
        this.afterCommit = afterCommit;
    }

    public BookingDtoEx checkout(Long clinicId, Long bookingId) {
        ClinicMember actor = tenant.requireMember(clinicId, DESK);
        Booking booking = bookingRepositoryEx
            .findOneByIdAndClinic_Id(bookingId, clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));

        BookingState from = booking.getState();
        BookingStateMachineEx.assertTransition(from, BookingState.DONE);

        BigDecimal due = billing.totalDue(bookingId);
        BigDecimal paid = paymentRepositoryEx.totalPaidForBooking(bookingId);
        BigDecimal balance = due.subtract(paid);

        if (balance.compareTo(BigDecimal.ZERO) > 0) {
            // Closed with money owed: recognise the revenue + the doctor's share, and book the
            // remainder as a receivable on the patient rather than pretending cash arrived.
            var split = payments.splitFor(clinicId, booking, balance);
            payments.postAllocation(
                booking.getClinic(),
                booking,
                split,
                accounts.patientAccount(booking.getClinic(), LedgerAccountType.PATIENT_CREDIT, booking.getAccount()),
                balance,
                TransactionKind.VISIT_PAYMENT,
                actor.getUserProfile(),
                null,
                null
            );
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
        afterCommit.run(() -> bookingSearchRepository.index(booking));
        return OpsMapperEx.from(booking);
    }
}
