package com.remotiex.clinicos.web.rest.ex.vm;

import com.remotiex.clinicos.domain.enumeration.BillingInterval;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** The ClinicOS team moving a clinic to a public plan, or to a custom one made for it. Exactly one of the two. */
public record SupportPlanVM(Long planId, @Valid Custom custom, @NotBlank @Size(max = 200) String reason) {
    /** {@code price} is before VAT. A null maximum means unlimited. */
    public record Custom(
        @NotNull BillingInterval billingInterval,
        @NotNull @DecimalMin("1") @Digits(integer = 7, fraction = 2) BigDecimal price,
        @Min(1) @Max(1000) Integer maxDoctors,
        @Min(0) @Max(1000) Integer maxReceptionists
    ) {}
}
