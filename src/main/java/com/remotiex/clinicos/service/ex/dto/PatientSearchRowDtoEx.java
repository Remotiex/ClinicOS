package com.remotiex.clinicos.service.ex.dto;

import java.time.LocalDate;

/**
 * One S-05 search hit: the person, their phone, and the trust signals the receptionist needs at a
 * glance — the no-show badge (FR-26: "no-showed 3 of last 5") and whether they've ever completed a
 * visit (FR-64: no completed visit ⇒ first-visit fee applies).
 */
public record PatientSearchRowDtoEx(
    Long profileId,
    String fullName,
    Integer birthYear,
    String gender,
    String fileNumber,
    Long accountId,
    String phone,
    Boolean isBlocked,
    long completedVisits,
    long noShowCount,
    long totalBookings,
    LocalDate lastVisitDate
) {}
