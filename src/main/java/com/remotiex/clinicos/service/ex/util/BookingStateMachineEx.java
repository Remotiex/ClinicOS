package com.remotiex.clinicos.service.ex.util;

import static com.remotiex.clinicos.domain.enumeration.BookingState.*;

import com.remotiex.clinicos.domain.enumeration.BookingState;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * The booking/visit state machine (docs/clinic-data-model.md §2). Exactly the documented transitions —
 * nothing invented. Every state change must pass through {@link #assertTransition}.
 *
 * <p>Key rule: {@code IN_ROOM → SERVED} is triggered by "next" ALONE — the clinical flow never waits
 * for money. Payment happens at {@code SERVED → DONE}, or the visit closes with a balance due.
 */
public final class BookingStateMachineEx {

    private static final Map<BookingState, Set<BookingState>> LEGAL = new EnumMap<>(BookingState.class);

    static {
        LEGAL.put(PENDING_PAYMENT, EnumSet.of(PENDING_APPROVAL, EXPIRED));
        LEGAL.put(PENDING_APPROVAL, EnumSet.of(CONFIRMED, REJECTED, EXPIRED));
        LEGAL.put(CONFIRMED, EnumSet.of(CHECKED_IN, CANCELLED_PATIENT, CANCELLED_CLINIC, NO_SHOW));
        LEGAL.put(CHECKED_IN, EnumSet.of(IN_ROOM));
        LEGAL.put(IN_ROOM, EnumSet.of(SERVED));
        LEGAL.put(SERVED, EnumSet.of(DONE));
        // Terminal: DONE, NO_SHOW, CANCELLED_PATIENT, CANCELLED_CLINIC, REJECTED, EXPIRED
        LEGAL.put(DONE, EnumSet.noneOf(BookingState.class));
        LEGAL.put(NO_SHOW, EnumSet.noneOf(BookingState.class));
        LEGAL.put(CANCELLED_PATIENT, EnumSet.noneOf(BookingState.class));
        LEGAL.put(CANCELLED_CLINIC, EnumSet.noneOf(BookingState.class));
        LEGAL.put(REJECTED, EnumSet.noneOf(BookingState.class));
        LEGAL.put(EXPIRED, EnumSet.noneOf(BookingState.class));
    }

    private BookingStateMachineEx() {}

    public static boolean isLegal(BookingState from, BookingState to) {
        return LEGAL.getOrDefault(from, Set.of()).contains(to);
    }

    public static void assertTransition(BookingState from, BookingState to) {
        if (!isLegal(from, to)) {
            throw new BadRequestAlertException("Illegal booking transition " + from + " → " + to, "booking", "illegaltransition");
        }
    }

    public static boolean isTerminal(BookingState state) {
        return LEGAL.getOrDefault(state, Set.of()).isEmpty();
    }

    /** States in which a booking still occupies a slot (used for duplicate protection). */
    public static Set<BookingState> liveStates() {
        return EnumSet.of(PENDING_PAYMENT, PENDING_APPROVAL, CONFIRMED, CHECKED_IN, IN_ROOM, SERVED);
    }

    /**
     * States in which a booking <b>consumes a seat</b> against the shift's capacity.
     *
     * <p>This is deliberately NOT {@link #liveStates()}. It adds {@code DONE}, because a patient who
     * has been seen and paid still took one of the doctor's slots — if DONE freed a seat, capacity
     * would silently regrow as the shift progressed and a 20-patient shift could serve 40.
     *
     * <p>Everything absent from this set <b>returns the seat to the shift</b>: the four cancel-ish
     * terminals ({@code CANCELLED_PATIENT, CANCELLED_CLINIC, REJECTED, EXPIRED}) and {@code NO_SHOW}.
     * That is exactly FR-42's list of events that free a number for the waitlist.
     *
     * <p>Note what is NOT returned: the <b>number</b>. Numbers come off a monotonic counter and are
     * never reused, so the patient who cancelled نمرة 7 does not hand ٧ to the next caller — they get
     * the next fresh number. Seats are counted; numbers are spent. See
     * {@code ShiftInstanceRepositoryEx#claimQueueNumberWithinCapacity}.
     */
    public static Set<BookingState> seatConsumingStates() {
        return EnumSet.of(PENDING_PAYMENT, PENDING_APPROVAL, CONFIRMED, CHECKED_IN, IN_ROOM, SERVED, DONE);
    }

    /** The same set as {@link #seatConsumingStates()}, as names — for binding into native queries. */
    public static Set<String> seatConsumingStateNames() {
        return seatConsumingStates()
            .stream()
            .map(Enum::name)
            .collect(java.util.stream.Collectors.toCollection(java.util.LinkedHashSet::new));
    }
}
