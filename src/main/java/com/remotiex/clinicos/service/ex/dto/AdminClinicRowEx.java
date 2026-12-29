package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.SubscriptionStatus;
import java.time.Instant;
import java.time.LocalDate;

/** One clinic in the ClinicOS team's list. {@code lastActivityAt} is null when nothing was ever booked; the last two are the clinic's
 * subscription to ClinicOS. */
public record AdminClinicRowEx(
    Long clinicId,
    String name,
    String specialty,
    Instant createdAt,
    Instant lastActivityAt,
    String ownerFullName,
    String ownerPhone,
    Setup setup,
    SubscriptionStatus subscription,
    LocalDate coveredUntil
) {
    /** Which setup steps are done. {@code pay} means that every active doctor has a pay agreement. */
    public record Setup(boolean doctor, boolean services, boolean shifts, boolean pay, boolean policy) {}
}
