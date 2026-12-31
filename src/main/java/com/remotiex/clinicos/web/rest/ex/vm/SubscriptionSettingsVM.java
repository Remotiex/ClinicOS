package com.remotiex.clinicos.web.rest.ex.vm;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SubscriptionSettingsVM(
    @NotNull @Min(1) @Max(90) Integer trialDays,
    @NotNull @Min(0) @Max(30) Integer graceDays,
    @NotBlank @Size(max = 200) String reason
) {}
