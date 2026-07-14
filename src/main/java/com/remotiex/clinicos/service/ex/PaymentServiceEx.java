package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.BookingLine;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.LedgerAccount;
import com.remotiex.clinicos.domain.LedgerTransaction;
import com.remotiex.clinicos.domain.Payment;
import com.remotiex.clinicos.domain.Receipt;
import com.remotiex.clinicos.domain.ShiftInstance;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.domain.enumeration.CollectionBy;
import com.remotiex.clinicos.domain.enumeration.CompModel;
import com.remotiex.clinicos.domain.enumeration.LedgerAccountType;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.TransactionKind;
import com.remotiex.clinicos.repository.ex.BookingLineRepositoryEx;
import com.remotiex.clinicos.repository.ex.BookingRepositoryEx;
import com.remotiex.clinicos.repository.ex.PaymentRepositoryEx;
import com.remotiex.clinicos.repository.ex.ReceiptRepositoryEx;
import com.remotiex.clinicos.repository.search.PaymentSearchRepository;
import com.remotiex.clinicos.service.ex.CompensationAllocatorEx.Split;
import com.remotiex.clinicos.service.ex.LedgerPostingServiceEx.PostingLine;
import com.remotiex.clinicos.service.ex.LedgerPostingServiceEx.PostingRequest;
import com.remotiex.clinicos.service.ex.dto.PaymentDtoEx;
import com.remotiex.clinicos.service.ex.util.BookingStateMachineEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.EditPaymentVM;
import com.remotiex.clinicos.web.rest.ex.vm.RecordPaymentVM;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Payments (FR-17). Recording one does three things in ONE transaction:
 * <ol>
 *   <li>posts the double-entry ledger, splitting the money per the agreement effective on the VISIT date,</li>
 *   <li>saves the {@link Payment},</li>
 *   <li>SYSTEM-SENDS the receipt (FR-56) — not optional, not a button.</li>
 * </ol>
 *
 * <p>Editing or voiding a payment (FR-59) REVERSES the original posting and issues a corrected receipt.
 * Nothing is ever silently rewritten.
 */
@Service
@Transactional
public class PaymentServiceEx {

    private static final MemberRole[] DESK = { MemberRole.OWNER, MemberRole.RECEPTIONIST };

    private final TenantContextEx tenant;
    private final BookingRepositoryEx bookingRepositoryEx;
    private final BookingLineRepositoryEx bookingLineRepositoryEx;
    private final PaymentRepositoryEx paymentRepositoryEx;
    private final ReceiptRepositoryEx receiptRepositoryEx;
    private final LedgerPostingServiceEx ledger;
    private final LedgerAccountProvisionerEx accounts;
    private final CompensationAllocatorEx allocator;
    private final ReceiptServiceEx receipts;
    private final AuditLogRecorderEx audit;
    private final PaymentSearchRepository paymentSearchRepository;
    private final AfterCommitExecutorEx afterCommit;

    public PaymentServiceEx(
        TenantContextEx tenant,
        BookingRepositoryEx bookingRepositoryEx,
        BookingLineRepositoryEx bookingLineRepositoryEx,
        PaymentRepositoryEx paymentRepositoryEx,
        ReceiptRepositoryEx receiptRepositoryEx,
        LedgerPostingServiceEx ledger,
        LedgerAccountProvisionerEx accounts,
        CompensationAllocatorEx allocator,
        ReceiptServiceEx receipts,
        AuditLogRecorderEx audit,
        PaymentSearchRepository paymentSearchRepository,
        AfterCommitExecutorEx afterCommit
    ) {
        this.tenant = tenant;
        this.bookingRepositoryEx = bookingRepositoryEx;
        this.bookingLineRepositoryEx = bookingLineRepositoryEx;
        this.paymentRepositoryEx = paymentRepositoryEx;
        this.receiptRepositoryEx = receiptRepositoryEx;
        this.ledger = ledger;
        this.accounts = accounts;
        this.allocator = allocator;
        this.receipts = receipts;
        this.audit = audit;
        this.paymentSearchRepository = paymentSearchRepository;
        this.afterCommit = afterCommit;
    }

    public PaymentDtoEx record(Long clinicId, Long bookingId, RecordPaymentVM vm) {
        ClinicMember actor = tenant.requireMember(clinicId, DESK);

        if (vm.getClientId() != null) {
            var replay = paymentRepositoryEx.findOneByClientId(vm.getClientId());
            if (replay.isPresent()) {
                return toDto(replay.orElseThrow());
            }
        }

        Booking booking = load(clinicId, bookingId);
        if (isUnbillable(booking)) {
            throw new BadRequestAlertException("Cannot take payment for a " + booking.getState() + " visit", "payment", "visitnotbillable");
        }

        Split split = splitFor(clinicId, booking, vm.getAmount());
        guardSelfCollected(split);

        Clinic clinic = booking.getClinic();
        LedgerTransaction tx = postAllocation(
            clinic,
            booking,
            split,
            cashAccount(clinic),
            vm.getAmount(),
            TransactionKind.VISIT_PAYMENT,
            actor.getUserProfile(),
            null,
            vm.getClientId()
        );

        Payment payment = new Payment()
            .clinic(clinic)
            .booking(booking)
            .transaction(tx)
            .method(vm.getMethod())
            .amount(vm.getAmount())
            .screenshotUrl(vm.getScreenshotUrl())
            .verifiedBy(actor.getUserProfile())
            .clientId(vm.getClientId());
        paymentRepositoryEx.save(payment);
        afterCommit.run(() -> paymentSearchRepository.index(payment));

        // FR-56: the receipt goes out because a payment was recorded — the receptionist has no say.
        receipts.issueFor(payment);

        audit.record(clinic, actor.getUserProfile(), "Payment", payment.getId(), "RECORD", null, "amount=" + vm.getAmount());
        return toDto(payment);
    }

    /**
     * FR-59: edit or void ({@code amount = 0}). Reverses the original posting, posts the corrected one,
     * and re-sends a corrected receipt at the next version of the same receipt number.
     */
    public PaymentDtoEx edit(Long clinicId, Long paymentId, EditPaymentVM vm) {
        ClinicMember actor = tenant.requireMember(clinicId, DESK);
        return applyCorrection(clinicId, paymentId, vm.getAmount(), vm.getReason(), actor.getUserProfile(), TransactionKind.VISIT_PAYMENT);
    }

    /**
     * The owner overriding a recorded amount (FR-47) — same mechanics, but posted as OWNER_OVERRIDE with
     * a mandatory reason so it shows up distinctly in settlements and the audit log. Also used to
     * resolve a complaint by adjustment (FR-58).
     */
    public PaymentDtoEx applyCorrection(
        Long clinicId,
        Long paymentId,
        BigDecimal correctedAmount,
        String reason,
        UserProfile actor,
        TransactionKind kind
    ) {
        Payment payment = paymentRepositoryEx
            .findOneByIdAndClinic_Id(paymentId, clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));
        BigDecimal before = payment.getAmount();
        Booking booking = payment.getBooking();
        Clinic clinic = payment.getClinic();

        // 1. Reverse the original — never edit posted entries.
        LedgerTransaction reversal = ledger.reverse(payment.getTransaction(), actor, reason);

        // 2. Post the corrected amount (skip entirely when voiding to zero).
        LedgerTransaction corrected = reversal;
        if (correctedAmount.compareTo(BigDecimal.ZERO) > 0) {
            Split split = splitFor(clinicId, booking, correctedAmount);
            guardSelfCollected(split);
            corrected = postAllocation(
                clinic,
                booking,
                split,
                cashAccount(clinic),
                correctedAmount,
                kind,
                actor,
                kind == TransactionKind.OWNER_OVERRIDE ? reason : null,
                null
            );
        }

        payment.setAmount(correctedAmount);
        payment.setTransaction(corrected);
        paymentRepositoryEx.save(payment);
        afterCommit.run(() -> paymentSearchRepository.index(payment));

        // 3. Corrected receipt — same number, next version, re-sent. Silent edits are impossible.
        receipts.supersede(payment, correctedAmount);

        audit.record(
            clinic,
            actor,
            "Payment",
            payment.getId(),
            correctedAmount.compareTo(BigDecimal.ZERO) == 0 ? "VOID" : "EDIT",
            "amount=" + before,
            "amount=" + correctedAmount + "; reason=" + reason
        );
        return toDto(payment);
    }

    // --- ledger shaping -------------------------------------------------------------------------

    /**
     * The canonical visit posting:
     * <pre>
     *   &lt;debit account&gt;  +amount        (CLINIC_CASH when collected, PATIENT_CREDIT when owed)
     *   CLINIC_REVENUE     -clinicShare
     *   DOCTOR_PAYABLE     -doctorShare    (negative ⇒ the clinic owes the doctor)
     * </pre>
     * Zero-value lines are dropped (a 100%-to-doctor rent split would otherwise post a noisy 0).
     */
    LedgerTransaction postAllocation(
        Clinic clinic,
        Booking booking,
        Split split,
        LedgerAccount debitAccount,
        BigDecimal amount,
        TransactionKind kind,
        UserProfile actor,
        String overrideReason,
        java.util.UUID clientId
    ) {
        ClinicMember doctor = booking.getShiftInstance().getDoctorMember();
        List<PostingLine> lines = new ArrayList<>();
        lines.add(new PostingLine(debitAccount, amount, "visit " + booking.getId()));
        addIfNonZero(lines, accounts.clinicAccount(clinic, LedgerAccountType.CLINIC_REVENUE), split.clinicShare().negate(), "clinic share");
        addIfNonZero(
            lines,
            accounts.doctorAccount(clinic, LedgerAccountType.DOCTOR_PAYABLE, doctor),
            split.doctorShare().negate(),
            "doctor share"
        );

        return ledger.post(new PostingRequest(clinic, kind, lines, booking, booking.getShiftInstance(), actor, overrideReason, clientId));
    }

    LedgerAccount cashAccount(Clinic clinic) {
        return accounts.clinicAccount(clinic, LedgerAccountType.CLINIC_CASH);
    }

    /**
     * The split for this visit, from the agreement effective on the VISIT DATE, allocated PER LINE.
     *
     * <p>The lines matter: a كشف and a فتح ملف on the same bill do NOT share one percentage (FR-18/64).
     */
    Split splitFor(Long clinicId, Booking booking, BigDecimal amount) {
        ShiftInstance shift = booking.getShiftInstance();
        ClinicMember doctor = shift.getDoctorMember();
        LocalDate visitDate = shift.getDate();
        List<BookingLine> lines = bookingLineRepositoryEx.findByBooking_IdOrderByIdAsc(booking.getId());
        return allocator.split(clinicId, doctor.getId(), visitDate, amount, lines);
    }

    /**
     * FR-53: when a renting doctor collects his own cash, the clinic's drawer never sees it — only the
     * rent accrues. Recording such a payment at the desk would invent money, so refuse it.
     */
    private void guardSelfCollected(Split split) {
        if (split.model() == CompModel.SHIFT_RENT && split.agreement().getCollectionBy() == CollectionBy.DOCTOR) {
            throw new BadRequestAlertException(
                "This doctor collects his own fees (collectionBy=DOCTOR) — the clinic records no payment, only shift rent",
                "payment",
                "selfcollected"
            );
        }
    }

    private static void addIfNonZero(List<PostingLine> lines, LedgerAccount account, BigDecimal amount, String memo) {
        if (amount != null && amount.compareTo(BigDecimal.ZERO) != 0) {
            lines.add(new PostingLine(account, amount, memo));
        }
    }

    private boolean isUnbillable(Booking booking) {
        return switch (booking.getState()) {
            case CANCELLED_PATIENT, CANCELLED_CLINIC, REJECTED, EXPIRED, NO_SHOW -> true;
            default -> BookingStateMachineEx.isTerminal(booking.getState()) && booking.getState().name().startsWith("CANCELLED");
        };
    }

    private Booking load(Long clinicId, Long bookingId) {
        return bookingRepositoryEx
            .findOneByIdAndClinic_Id(bookingId, clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
    }

    PaymentDtoEx toDto(Payment p) {
        Receipt receipt = receiptRepositoryEx.findFirstByPayment_IdOrderByVersionDesc(p.getId()).orElse(null);
        return new PaymentDtoEx(
            p.getId(),
            p.getBooking() != null ? p.getBooking().getId() : null,
            p.getMethod(),
            p.getAmount(),
            p.getTransaction() != null ? p.getTransaction().getId() : null,
            receipt != null ? receipt.getId() : null,
            receipt != null ? receipt.getReceiptNo() : null,
            receipt != null ? receipt.getVersion() : null,
            p.getClientId()
        );
    }
}
