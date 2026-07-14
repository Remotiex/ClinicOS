package com.remotiex.clinicos.service.ex.util;

import static com.remotiex.clinicos.domain.enumeration.BookingState.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.domain.enumeration.BookingState;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Capacity is enforced against SEATS, not against the number counter (FR-24, FR-42).
 *
 * <p>Regression guard for the bug where a cancelled booking permanently burnt a seat: the shift's
 * counter had run past capacity, so a cap-20 shift with one cancellation held 19 patients and could
 * never take a 20th again. These tests pin the exact state set the capacity SQL binds — get this set
 * wrong and the shift either bricks (as before) or silently over-serves.
 */
class SeatCapacityExTest {

    @Test
    @DisplayName("cancellations, rejections, expiry and no-show all GIVE THE SEAT BACK (FR-42)")
    void theseFreeTheSeat() {
        Set<BookingState> consuming = BookingStateMachineEx.seatConsumingStates();

        // FR-42 lists exactly these as the events that free a number for the waitlist.
        assertThat(consuming).doesNotContain(CANCELLED_PATIENT, CANCELLED_CLINIC, REJECTED, EXPIRED, NO_SHOW);
    }

    @Test
    @DisplayName("a DONE visit still OCCUPIES its seat — otherwise capacity regrows as the shift runs")
    void doneStillOccupiesItsSeat() {
        // The trap: DONE is absent from liveStates() (which exists for duplicate-protection), so reusing
        // liveStates() for capacity would hand out a fresh seat every time a patient finished — a cap-20
        // shift would serve 40. seatConsumingStates() is liveStates() PLUS done.
        assertThat(BookingStateMachineEx.liveStates()).doesNotContain(DONE);
        assertThat(BookingStateMachineEx.seatConsumingStates()).contains(DONE);
        assertThat(BookingStateMachineEx.seatConsumingStates()).containsAll(BookingStateMachineEx.liveStates());
    }

    @Test
    @DisplayName("every state that is not a seat-freeing terminal consumes a seat — no state is unclassified")
    void everyStateIsClassified() {
        Set<BookingState> freeing = Set.of(CANCELLED_PATIENT, CANCELLED_CLINIC, REJECTED, EXPIRED, NO_SHOW);
        Set<BookingState> consuming = BookingStateMachineEx.seatConsumingStates();

        for (BookingState state : BookingState.values()) {
            assertThat(consuming.contains(state) ^ freeing.contains(state))
                .as("%s must be exactly one of seat-consuming / seat-freeing", state)
                .isTrue();
        }
    }

    @Test
    @DisplayName("the names bound into the native capacity query match the enum set exactly")
    void nameBindingMatchesTheEnumSet() {
        // The capacity SQL is native, so states go over the wire as strings. A typo here silently
        // widens capacity (unmatched name ⇒ row not counted ⇒ free seat), so pin it.
        assertThat(BookingStateMachineEx.seatConsumingStateNames())
            .containsExactlyInAnyOrder("PENDING_PAYMENT", "PENDING_APPROVAL", "CONFIRMED", "CHECKED_IN", "IN_ROOM", "SERVED", "DONE")
            .hasSameSizeAs(BookingStateMachineEx.seatConsumingStates());
    }

    @Test
    @DisplayName("the seat rule and the number rule disagree on purpose: a cancelled نمرة is spent, its seat is not")
    void seatsAreCountedNumbersAreSpent() {
        // Narrative of the fixed bug, expressed as arithmetic. Shift: capacity 20.
        int capacity = 20;
        int numbersIssued = 20; // #1..#20 handed out; counter now sits at 21
        int cancellations = 1; // #7 cancels

        int counterNow = numbersIssued + 1;
        int occupiedSeats = numbersIssued - cancellations;

        // OLD rule gated on the counter: 21 <= 20 is false ⇒ shift bricked despite an empty chair.
        assertThat(counterNow <= capacity).isFalse();

        // NEW rule gates on seats: 19 < 20 ⇒ one seat genuinely free, booking allowed.
        assertThat(occupiedSeats).isLessThan(capacity);

        // And the newcomer does NOT inherit نمرة 7 — they get #21 off the counter. Numbers never repeat.
        assertThat(counterNow).isEqualTo(21).isGreaterThan(capacity);
    }
}
