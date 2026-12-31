package com.remotiex.clinicos.web.rest.ex.vm;

import com.remotiex.clinicos.domain.enumeration.PlanFeature;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * @param maximum only for a counted feature; null for no limit
 * @param lastDay null for one without an end
 */
public record EntitlementExceptionVM(
    @NotNull PlanFeature feature,
    boolean enabled,
    @Min(1) @Max(10000) Integer maximum,
    LocalDate lastDay,
    @NotBlank @Size(max = 200) String reason
) {}
