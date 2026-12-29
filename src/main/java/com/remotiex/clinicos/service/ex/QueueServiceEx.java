package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.enumeration.ActorKind;
import com.remotiex.clinicos.domain.enumeration.BookingMode;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.QueuePolicy;
import com.remotiex.clinicos.repository.ex.BookingRepositoryEx;
import com.remotiex.clinicos.service.ex.BillingServiceEx.VisitTotals;
import com.remotiex.clinicos.service.ex.dto.BookingDtoEx;
import com.remotiex.clinicos.service.ex.mapper.OpsMapperEx;
import com.remotiex.clinicos.service.ex.util.BookingStateMachineEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.CancelBookingVM;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * The live queue (day-of-visit). Every state change is guarded by {@link BookingStateMachineEx} and
 * writes a {@code BookingEvent} — no silent mutations.
 *
 * <p><b>The queue never waits for money:</b> {@code IN_ROOM → SERVED} is triggered by "next" alone, so
 * the doctor takes the next patient while this one settles at the desk. Payment lands at
 * {@code SERVED → DONE} (or the visit closes with a balance due — see the financials phase).
 *
 * <p><b>Number vs. position:</b> {@code queueNumber} is assigned once and never changes.
 * {@code queuePosition} is what skip/return reorder — a returning patient is put back at the front.
 */
@Service
@Transactional
public class QueueServiceEx {

    /** The doctor taps "next" from their own phone, so DOCTOR may advance the queue too (FR-13). */
    private static final MemberRole[] DESK = { MemberRole.OWNER, MemberRole.RECEPTIONIST };
    private static final MemberRole[] DESK_OR_DOCTOR = { MemberRole.OWNER, MemberRole.RECEPTIONIST, MemberRole.DOCTOR };

    private final TenantContextEx tenant;
    private final BookingRepositoryEx bookingRepositoryEx;
    private final BookingEventRecorderEx events;
    private final BillingServiceEx billing;
    private final CompensationAllocatorEx compensation;

    public QueueServiceEx(
        TenantContextEx tenant,
        BookingRepositoryEx bookingRepositoryEx,
        BookingEventRecorderEx events,
        BillingServiceEx billing,
        CompensationAllocatorEx compensation
    ) {
        this.tenant = tenant;
        this.bookingRepositoryEx = bookingRepositoryEx;
        this.events = events;
        this.billing = billing;
        this.compensation = compensation;
    }

    /**
     * The queue screen, in TRUE SERVING ORDER. Render it as returned — do not re-sort on the client.
     *
     * <p>Ordering is by state first (whoever is in the room, then whoever is waiting, then whoever has
     * not arrived, then the closed rows), and only then by position/number. A single numeric sort cannot
     * express this: a checked-in patient must outrank a not-yet-arrived one even when their number is
     * higher — which is precisely what ARRIVAL_ORDER means.
     */
    @Transactional(readOnly = true)
    public List<BookingDtoEx> getQueue(Long clinicId, Long shiftInstanceId) {
        ClinicMember caller = tenant.requireMember(clinicId);
        Map<Long, VisitTotals> totals = billing.totalsInShift(clinicId, shiftInstanceId);
        return bookingRepositoryEx
            .findByShiftInstance_IdOrderByQueuePositionAscQueueNumberAsc(shiftInstanceId)
            .stream()
            .filter(b -> b.getClinic() != null && clinicId.equals(b.getClinic().getId()))
            .sorted(SERVING_ORDER)
            .map(b -> {
                if (compensation.hidesVisitAmounts(caller, b.getShiftInstance().getDate())) {
                    return OpsMapperEx.from(b);
                }
                VisitTotals bill = totals.getOrDefault(b.getId(), VisitTotals.NONE);
                return caller.getRole() == MemberRole.DOCTOR
                    ? OpsMapperEx.from(b, bill.due(), bill.paid(), null)
                    : OpsMapperEx.forDesk(b, bill.due(), bill.paid());
            })
            .toList();
    }

    /** In the room → waiting (by position) → not yet arrived (by number) → pending → closed. */
    private static final Comparator<Booking> SERVING_ORDER = Comparator.comparingInt(QueueServiceEx::stateRank)
        .thenComparing(b -> b.getQueuePosition() == null ? Integer.MAX_VALUE : b.getQueuePosition())
        .thenComparing(b -> b.getQueueNumber() == null ? Integer.MAX_VALUE : b.getQueueNumber());

    private static int stateRank(Booking b) {
        return switch (b.getState()) {
            case IN_ROOM -> 0;
            case CHECKED_IN -> 1;
            case CONFIRMED -> 2;
            case PENDING_PAYMENT, PENDING_APPROVAL -> 3;
            default -> 4; // SERVED / DONE / NO_SHOW / CANCELLED_* / REJECTED / EXPIRED
        };
    }

    /**
     * Check-in — and this is where FR-12's queue policy actually bites.
     *
     * <ul>
     *   <li><b>STRICT_NUMBER</b> — serve strictly by نمرة. Arriving early buys you nothing; the position
     *       stays equal to the number.</li>
     *   <li><b>ARRIVAL_ORDER</b> — serve by who actually turned up. The arriving patient is appended to
     *       the back of the line, so the queue reflects check-in reality rather than booking order.
     *       Number 12 arriving before number 3 is seen first.</li>
     * </ul>
     *
     * The نمرة never changes either way — only the position does.
     */
    public BookingDtoEx checkIn(Long clinicId, Long bookingId) {
        ClinicMember actor = tenant.requireMember(clinicId, DESK);
        Booking booking = load(clinicId, bookingId);
        BookingState from = booking.getState();
        BookingStateMachineEx.assertTransition(from, BookingState.CHECKED_IN);

        booking.setState(BookingState.CHECKED_IN);
        if (queuePolicyOf(booking) == QueuePolicy.ARRIVAL_ORDER) {
            Integer max = bookingRepositoryEx.maxQueuePosition(booking.getShiftInstance().getId());
            booking.setQueuePosition((max == null ? 0 : max) + 1);
        }
        bookingRepositoryEx.save(booking);
        events.record(booking, from, BookingState.CHECKED_IN, ActorKind.USER, actor.getUserProfile(), "check-in");
        return OpsMapperEx.from(booking);
    }

    private static QueuePolicy queuePolicyOf(Booking booking) {
        QueuePolicy policy = booking.getClinic() != null ? booking.getClinic().getQueuePolicy() : null;
        return policy != null ? policy : QueuePolicy.STRICT_NUMBER;
    }

    /** The doctor (or desk) calls the next patient in. */
    public BookingDtoEx callIn(Long clinicId, Long bookingId) {
        return transition(clinicId, bookingId, BookingState.IN_ROOM, "next", DESK_OR_DOCTOR);
    }

    /** Patient leaves the room — the queue advances immediately, payment is NOT required here. */
    public BookingDtoEx serve(Long clinicId, Long bookingId) {
        return transition(clinicId, bookingId, BookingState.SERVED, "served", DESK_OR_DOCTOR);
    }

    // SERVED → DONE is NOT here: checkout must post the ledger (and a receivable for a walkout),
    // so it lives in CheckoutServiceEx. The queue shows each visit's total but never moves money.

    public BookingDtoEx noShow(Long clinicId, Long bookingId) {
        return transition(clinicId, bookingId, BookingState.NO_SHOW, "no-show", DESK);
    }

    public BookingDtoEx cancel(Long clinicId, Long bookingId, CancelBookingVM vm) {
        ClinicMember actor = tenant.requireMember(clinicId, DESK);
        Booking booking = load(clinicId, bookingId);
        BookingState target = vm.isByPatient() ? BookingState.CANCELLED_PATIENT : BookingState.CANCELLED_CLINIC;
        BookingStateMachineEx.assertTransition(booking.getState(), target);

        BookingState from = booking.getState();
        booking.setState(target);
        booking.setCancellationReason(vm.getReason());

        // FR-24: a cancellation "frees the number". On a SLOTS shift that is literal — the 11:30 must be
        // re-offerable. The slot lives in queueNumber, and unique(shift_instance_id, queue_number) would
        // otherwise keep the cancelled row squatting on it forever, so we release it. The slot is
        // preserved in the audit trail rather than on the dead booking.
        String released = "";
        if (BookingServiceEx.bookingModeOf(booking.getShiftInstance()) == BookingMode.SLOTS && booking.getQueueNumber() != null) {
            released = " (released slot " + booking.getQueueNumber() + ")";
            booking.setQueueNumber(null);
        }
        bookingRepositoryEx.save(booking);
        events.record(booking, from, target, ActorKind.USER, actor.getUserProfile(), vm.getReason() + released);
        return OpsMapperEx.from(booking);
    }

    /**
     * FR-16 skip: the patient stepped out. State stays CHECKED_IN and the NUMBER is untouched — only
     * the position moves to the back of the queue.
     */
    public BookingDtoEx skip(Long clinicId, Long bookingId) {
        ClinicMember actor = tenant.requireMember(clinicId, DESK);
        Booking booking = load(clinicId, bookingId);
        if (booking.getState() != BookingState.CHECKED_IN) {
            throw new BadRequestAlertException("Only a CHECKED_IN patient can be skipped", "booking", "notcheckedin");
        }
        Integer max = bookingRepositoryEx.maxQueuePosition(booking.getShiftInstance().getId());
        booking.setIsSkipped(true);
        booking.setQueuePosition((max == null ? 0 : max) + 1);
        bookingRepositoryEx.save(booking);
        events.record(booking, BookingState.CHECKED_IN, BookingState.CHECKED_IN, ActorKind.USER, actor.getUserProfile(), "skip");
        return OpsMapperEx.from(booking);
    }

    /** The skipped patient came back — "لما يرجع يدخل على طول": inserted ahead of everyone still waiting. */
    public BookingDtoEx returnToQueue(Long clinicId, Long bookingId) {
        ClinicMember actor = tenant.requireMember(clinicId, DESK);
        Booking booking = load(clinicId, bookingId);
        if (!Boolean.TRUE.equals(booking.getIsSkipped()) || booking.getState() != BookingState.CHECKED_IN) {
            throw new BadRequestAlertException("Only a skipped, CHECKED_IN patient can return", "booking", "notskipped");
        }
        Integer minWaiting = bookingRepositoryEx.minQueuePositionInState(booking.getShiftInstance().getId(), BookingState.CHECKED_IN);
        booking.setIsSkipped(false);
        booking.setQueuePosition((minWaiting == null ? 1 : minWaiting) - 1);
        bookingRepositoryEx.save(booking);
        events.record(booking, BookingState.CHECKED_IN, BookingState.CHECKED_IN, ActorKind.USER, actor.getUserProfile(), "return");
        return OpsMapperEx.from(booking);
    }

    private BookingDtoEx transition(Long clinicId, Long bookingId, BookingState target, String reason, MemberRole... roles) {
        ClinicMember actor = tenant.requireMember(clinicId, roles);
        Booking booking = load(clinicId, bookingId);
        BookingState from = booking.getState();
        BookingStateMachineEx.assertTransition(from, target);

        booking.setState(target);
        bookingRepositoryEx.save(booking);
        events.record(booking, from, target, ActorKind.USER, actor.getUserProfile(), reason);
        return OpsMapperEx.from(booking);
    }

    private Booking load(Long clinicId, Long bookingId) {
        return bookingRepositoryEx
            .findOneByIdAndClinic_Id(bookingId, clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
    }
}
