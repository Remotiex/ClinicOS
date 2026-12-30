package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.BillingInterval;
import java.math.BigDecimal;

/** {@code price} is before VAT and {@code total} includes it. A null maximum means unlimited. */
public record SubscriptionPlanDtoEx(
    Long id,
    String code,
    String nameAr,
    String nameEn,
    BillingInterval billingInterval,
    BigDecimal price,
    BigDecimal total,
    Integer maxDoctors,
    Integer maxReceptionists
) {}
