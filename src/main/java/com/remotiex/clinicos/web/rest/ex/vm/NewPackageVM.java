package com.remotiex.clinicos.web.rest.ex.vm;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** @param code never changes afterwards; the landing page's links use it */
public record NewPackageVM(@NotNull @Pattern(regexp = "[A-Z][A-Z0-9_]{1,29}") String code, @NotNull @Valid PackageDraftVM draft) {}
