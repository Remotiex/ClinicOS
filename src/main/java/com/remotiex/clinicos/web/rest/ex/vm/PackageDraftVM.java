package com.remotiex.clinicos.web.rest.ex.vm;

import com.remotiex.clinicos.domain.enumeration.BillingInterval;
import com.remotiex.clinicos.domain.enumeration.PlanFeature;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

/**
 * The whole next version of a package.
 *
 * @param revision of the draft it was edited from, or null when there was none
 * @param price before VAT
 * @param values one for every feature
 */
public record PackageDraftVM(
    Integer revision,
    @NotBlank @Size(max = 80) String nameAr,
    @NotBlank @Size(max = 80) String nameEn,
    @NotNull BillingInterval billingInterval,
    @NotNull @DecimalMin("1") @Digits(integer = 7, fraction = 2) BigDecimal price,
    @NotNull List<@Valid @NotNull Value> values
) {
    /** @param maximum only for a counted feature; null for no limit */
    public record Value(@NotNull PlanFeature feature, boolean enabled, @Min(1) @Max(10000) Integer maximum) {}
}
