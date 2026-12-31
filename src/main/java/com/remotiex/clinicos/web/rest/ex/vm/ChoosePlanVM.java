package com.remotiex.clinicos.web.rest.ex.vm;

import jakarta.validation.constraints.NotNull;

/** An owner choosing one of the public plans. */
public record ChoosePlanVM(@NotNull Long planId) {}
