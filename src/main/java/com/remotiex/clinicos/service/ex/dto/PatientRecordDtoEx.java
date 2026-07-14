package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.BookingState;
import java.time.LocalDate;
import java.util.List;

/**
 * The thin patient record (FR-40): identity + visit history. It exists to power follow-up (استشارة)
 * pricing, first-visit-fee detection, and the no-show history — NOT a full EMR.
 *
 * <p>{@code completedVisits == 0} ⇒ this profile has never completed a visit ⇒ first-visit fee applies
 * (FR-64). Prior no-shows/cancellations do NOT count as a completed visit.
 */
public record PatientRecordDtoEx(
    Long profileId,
    String fullName,
    Integer birthYear,
    String gender,
    String fileNumber,
    Long accountId,
    String phone,
    Boolean isBlocked,
    String blockReason,
    long completedVisits,
    long noShowCount,
    long totalBookings,
    LocalDate lastVisitDate,
    List<VisitDtoEx> visits
) {
    /** One past visit. {@code date} comes from the shift it belonged to. */
    public record VisitDtoEx(
        Long bookingId,
        LocalDate date,
        String doctorName,
        String visitTypeName,
        Long visitTypeServiceId,
        BookingState state,
        Integer queueNumber
    ) {}
}
