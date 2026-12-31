package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.PlanFeature;
import com.remotiex.clinicos.domain.enumeration.SubscriptionStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * A clinic on an older version of a package, and what moving it to the version on sale would do.
 *
 * @param price what it pays now, before VAT
 * @param from when it applies, or null when another change is waiting
 * @param atOnce nothing gets dearer or less
 * @param over features it uses more of than the new version allows. It keeps them, but can't add more
 * @param waiting MOVE when it is already scheduled, OTHER for another change of package
 */
public record PackageMoveDtoEx(
    Long clinicId,
    String clinicName,
    SubscriptionStatus status,
    int versionNo,
    BigDecimal price,
    LocalDate from,
    boolean atOnce,
    List<PlanFeature> over,
    Waiting waiting
) {
    public enum Waiting {
        MOVE,
        OTHER,
    }
}
