package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.BookingMode;
import com.remotiex.clinicos.domain.enumeration.ShiftStatus;
import java.time.LocalDate;

/**
 * A dated shift occurrence.
 *
 * <p><b>{@code bookingMode} changes how the seats work — branch your UI on it:</b>
 * <ul>
 *   <li><b>NUMBER</b> — the server hands out a sequential نمرة. {@code booked} = numbers issued
 *       ({@code nextQueueNumber - 1}). Numbers are <i>burnt</i>: a cancellation does not give the seat
 *       back (the waitlist, fast-follow, is what re-fills it).</li>
 *   <li><b>SLOTS</b> — the patient picks a time. {@code booked} = live bookings, so a cancellation
 *       <i>does</i> free the slot and {@code remaining} goes back up. {@code nextQueueNumber} is
 *       meaningless here — ignore it.</li>
 * </ul>
 * {@code remaining} may go negative in NUMBER mode via overbooking, which is intentional.
 */
public record ShiftInstanceDtoEx(
    Long id,
    Long templateId,
    Long doctorMemberId,
    String doctorName,
    LocalDate date,
    String startTime,
    String endTime,
    Integer capacity,
    ShiftStatus status,
    BookingMode bookingMode,
    Integer nextQueueNumber,
    Integer booked,
    Integer remaining,
    /** SLOTS only: minutes per appointment (window ÷ capacity). Null for NUMBER shifts. */
    Integer slotMinutes,
    /** The planned doctor, when another one took the shift. Null otherwise. */
    String replacedDoctorName,
    /** How many patients are on the waitlist. */
    long waiting
) {}
