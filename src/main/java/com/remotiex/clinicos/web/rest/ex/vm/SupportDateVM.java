package com.remotiex.clinicos.web.rest.ex.vm;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** A trial or free period: {@code until} is the first day that is not free. */
public record SupportDateVM(@NotNull LocalDate until, @NotBlank @Size(max = 200) String reason) {}
