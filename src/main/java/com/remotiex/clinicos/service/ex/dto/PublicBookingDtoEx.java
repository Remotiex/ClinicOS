package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.BookingState;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * What the patient sees at their booking link. No sign-in, so it never names the patient.
 *
 * @param time when their slot starts, or the shift for a clinic that works with numbers
 * @param queueNumber null for a clinic that works with times
 * @param price what the visit costs so far, or null when no service was chosen yet
 * @param policy null when the clinic has none
 */
public record PublicBookingDtoEx(
    String clinicName,
    String clinicAddress,
    String clinicPhone,
    String doctorName,
    LocalDate date,
    String time,
    Integer queueNumber,
    String serviceName,
    BigDecimal price,
    BookingState state,
    PolicyDtoEx policy
) {
    /** @param acceptedAt when the patient accepted this version, or null */
    public record PolicyDtoEx(Integer version, String contentJson, Instant acceptedAt) {}
}
