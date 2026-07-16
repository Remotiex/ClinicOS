package com.remotiex.clinicos.service.ex.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * One S-05 hit: an ACCOUNT (the phone) with its family PROFILES nested underneath, each carrying the
 * no-show badge / visit counts. Shared shape for {@code /patients/search} and {@code /patients/list}
 * — a search hit surfaces the WHOLE family (not just the profile whose name matched), same as the
 * exact-phone lookup ({@code PatientDtoEx}) already does.
 */
public record PatientAccountRowDtoEx(Long accountId, String phone, Boolean isBlocked, List<ProfileRowDtoEx> profiles) {
    public record ProfileRowDtoEx(
        Long profileId,
        String fullName,
        Integer birthYear,
        String gender,
        String fileNumber,
        long completedVisits,
        long noShowCount,
        long totalBookings,
        LocalDate lastVisitDate
    ) {}
}
