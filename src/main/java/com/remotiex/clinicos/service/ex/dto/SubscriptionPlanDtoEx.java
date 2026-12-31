package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.BillingInterval;
import java.math.BigDecimal;

/**
 * One version of a package.
 *
 * @param id the version's, so that an owner chooses exactly the price they saw
 * @param price before VAT; {@code total} includes it
 * @param maxDoctors null for no limit
 */
public record SubscriptionPlanDtoEx(
    Long id,
    String code,
    String nameAr,
    String nameEn,
    BillingInterval billingInterval,
    BigDecimal price,
    BigDecimal total,
    Integer maxDoctors
) {}
