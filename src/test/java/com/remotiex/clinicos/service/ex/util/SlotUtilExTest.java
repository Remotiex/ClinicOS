package com.remotiex.clinicos.service.ex.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.remotiex.clinicos.service.ex.util.SlotUtilEx.Slot;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** FR-03: slots are derived from the shift window ÷ capacity — no slot-duration column needed. */
class SlotUtilExTest {

    @Test
    @DisplayName("a 3-hour shift with capacity 20 yields twenty 9-minute slots, back to back")
    void derivesEvenlySpacedSlots() {
        List<Slot> slots = SlotUtilEx.slotsOf("11:00", "14:00", 20);

        assertThat(slots).hasSize(20);
        assertThat(SlotUtilEx.slotMinutes("11:00", "14:00", 20)).isEqualTo(9); // 180 / 20

        assertThat(slots.get(0).index()).isEqualTo(1);
        assertThat(slots.get(0).startTime()).isEqualTo("11:00");
        assertThat(slots.get(0).endTime()).isEqualTo("11:09");

        assertThat(slots.get(1).startTime()).isEqualTo("11:09"); // no gaps
        assertThat(slots.get(19).index()).isEqualTo(20);
        assertThat(slots.get(19).startTime()).isEqualTo("13:51");
    }

    @Test
    @DisplayName("slotAt(i) matches the i-th slot of the full list — indexes are 1-based")
    void slotAtAgreesWithTheList() {
        List<Slot> slots = SlotUtilEx.slotsOf("09:00", "12:00", 6); // 30-minute slots

        Slot third = SlotUtilEx.slotAt("09:00", "12:00", 6, 3);
        assertThat(third.startTime()).isEqualTo("10:00");
        assertThat(third.endTime()).isEqualTo("10:30");
        assertThat(third.startTime()).isEqualTo(slots.get(2).startTime());
    }

    @Test
    @DisplayName("a slotIndex outside 1..capacity is rejected")
    void rejectsOutOfRangeSlotIndex() {
        assertThatThrownBy(() -> SlotUtilEx.slotAt("09:00", "12:00", 6, 0))
            .isInstanceOf(BadRequestAlertException.class)
            .hasMessageContaining("between 1 and the shift capacity");

        assertThatThrownBy(() -> SlotUtilEx.slotAt("09:00", "12:00", 6, 7)).isInstanceOf(BadRequestAlertException.class);
    }

    @Test
    @DisplayName("a capacity too large to slot the window fails loudly instead of making zero-length slots")
    void rejectsUnslottableShift() {
        // 60 minutes cannot hold 90 appointments.
        assertThatThrownBy(() -> SlotUtilEx.slotsOf("09:00", "10:00", 90))
            .isInstanceOf(BadRequestAlertException.class)
            .hasMessageContaining("too high to slot");
    }

    @Test
    @DisplayName("an inverted or zero-length window is rejected")
    void rejectsInvalidWindow() {
        assertThatThrownBy(() -> SlotUtilEx.slotsOf("14:00", "11:00", 10))
            .isInstanceOf(BadRequestAlertException.class)
            .hasMessageContaining("endTime must be after startTime");
    }

    @Test
    @DisplayName("slot length floors — leftover minutes at the end of the shift are simply unused")
    void slotLengthFloors() {
        // 100 minutes / 3 = 33.33 → 33-minute slots; the last one ends at 10:39, leaving 1 spare minute.
        assertThat(SlotUtilEx.slotMinutes("09:00", "10:40", 3)).isEqualTo(33);
        assertThat(SlotUtilEx.slotsOf("09:00", "10:40", 3).get(2).endTime()).isEqualTo("10:39");
    }
}
