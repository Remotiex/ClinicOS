package com.remotiex.clinicos.service.ex.dto;

/**
 * One appointment slot in a {@code SLOTS} shift (FR-03). {@code slotIndex} is what you pass to
 * {@code POST /bookings}; it is stored as the booking's {@code queueNumber}.
 *
 * <p>A cancelled booking RELEASES its slot (FR-24 "frees the number"), so a freed time becomes
 * {@code taken: false} again and can be re-offered.
 */
public record SlotDtoEx(int slotIndex, String startTime, String endTime, boolean taken, Long bookingId, String patientName) {}
