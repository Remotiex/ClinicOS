package com.remotiex.clinicos.service.ex.util;

import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Time-slot geometry for {@code BookingMode.SLOTS} shifts (FR-03).
 *
 * <p><b>Slots are derived, not stored.</b> A shift already declares a window and a capacity —
 * "11:00–14:00, 20 patients" — so the slot length is simply {@code window / capacity} (here: 9 min).
 * Capacity therefore stays the single source of truth for how many people can book, and no schema
 * change is needed.
 *
 * <p>Slot indexes are <b>1-based</b> and map 1:1 onto {@code Booking.queueNumber}. That is deliberate:
 * the existing {@code unique(shift_instance_id, queue_number)} index then guarantees, at the database
 * level, that two patients can never hold the same slot — the same backstop that protects queue numbers.
 */
public final class SlotUtilEx {

    private SlotUtilEx() {}

    /** One appointment slot. {@code index} is 1-based and is stored as the booking's queueNumber. */
    public record Slot(int index, LocalTime start, LocalTime end) {
        public String startTime() {
            return start.toString();
        }

        public String endTime() {
            return end.toString();
        }
    }

    /** Minutes per slot = shift window ÷ capacity. */
    public static int slotMinutes(String startTime, String endTime, Integer capacity) {
        LocalTime start = parse(startTime, "startTime");
        LocalTime end = parse(endTime, "endTime");
        long windowMinutes = Duration.between(start, end).toMinutes();
        if (windowMinutes <= 0) {
            throw new BadRequestAlertException("Shift endTime must be after startTime", "shift", "invalidshiftwindow");
        }
        if (capacity == null || capacity <= 0) {
            throw new BadRequestAlertException("A slotted shift needs a positive capacity", "shift", "invalidcapacity");
        }
        int minutes = (int) (windowMinutes / capacity);
        if (minutes < 1) {
            // e.g. a 60-minute window with capacity 90 — you cannot fit 90 appointments into 60 minutes.
            throw new BadRequestAlertException(
                "Capacity " + capacity + " is too high to slot a " + windowMinutes + "-minute shift (each slot would be under a minute)",
                "shift",
                "shiftnotslottable"
            );
        }
        return minutes;
    }

    /** Every slot in the shift, in time order. */
    public static List<Slot> slotsOf(String startTime, String endTime, Integer capacity) {
        int minutes = slotMinutes(startTime, endTime, capacity);
        LocalTime start = parse(startTime, "startTime");

        List<Slot> slots = new ArrayList<>(capacity);
        for (int i = 1; i <= capacity; i++) {
            LocalTime slotStart = start.plusMinutes((long) (i - 1) * minutes);
            slots.add(new Slot(i, slotStart, slotStart.plusMinutes(minutes)));
        }
        return slots;
    }

    /** The single slot at a 1-based index, validating it is within capacity. */
    public static Slot slotAt(String startTime, String endTime, Integer capacity, int index) {
        if (capacity == null || index < 1 || index > capacity) {
            throw new BadRequestAlertException(
                "slotIndex must be between 1 and the shift capacity (" + capacity + ")",
                "booking",
                "invalidslot"
            );
        }
        int minutes = slotMinutes(startTime, endTime, capacity);
        LocalTime slotStart = parse(startTime, "startTime").plusMinutes((long) (index - 1) * minutes);
        return new Slot(index, slotStart, slotStart.plusMinutes(minutes));
    }

    private static LocalTime parse(String value, String field) {
        try {
            return LocalTime.parse(value);
        } catch (Exception e) {
            throw new BadRequestAlertException("Shift " + field + " must be HH:mm, got '" + value + "'", "shift", "invalidshifttime");
        }
    }
}
