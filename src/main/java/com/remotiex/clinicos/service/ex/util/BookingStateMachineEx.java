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
}
