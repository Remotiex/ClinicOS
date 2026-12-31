package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.BillingInterval;
import com.remotiex.clinicos.domain.enumeration.PlanFeature;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * A package in the ClinicOS team's console.
 *
 * @param clinics on any of its versions
 * @param monthly what they pay a month now, before VAT
 * @param versions newest first
 */
public record PackageDtoEx(Long id, String code, boolean onSale, long clinics, BigDecimal monthly, List<Version> versions) {
    public record Version(
        Long id,
        int versionNo,
        Status status,
        String nameAr,
        String nameEn,
        BillingInterval billingInterval,
        BigDecimal price,
        LocalDate onSaleFrom,
        int revision,
        Instant updatedAt,
        String updatedBy,
        Instant publishedAt,
        String publishedBy,
        long clinics,
        List<Value> values
    ) {}

    public enum Status {
        DRAFT,
        /** Published, for a day that hasn't come yet. */
        SCHEDULED,
        /** What new clinics get, as long as the package is sold at all. */
        CURRENT,
        OLD,
    }

    public record Value(PlanFeature feature, boolean counted, boolean built, boolean enabled, Integer maximum) {}
}
