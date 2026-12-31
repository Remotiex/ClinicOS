package com.remotiex.clinicos.web.rest.ex.vm;

import com.remotiex.clinicos.domain.enumeration.SwitchMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;

/** @param clinicIds only for CHOSEN */
public record FeatureSwitchVM(@NotNull SwitchMode mode, Set<@NotNull Long> clinicIds, @NotBlank @Size(max = 200) String reason) {}
