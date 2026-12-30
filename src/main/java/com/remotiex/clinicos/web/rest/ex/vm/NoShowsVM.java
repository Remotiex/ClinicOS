package com.remotiex.clinicos.web.rest.ex.vm;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.Set;

public record NoShowsVM(@NotNull LocalDate date, @NotNull Set<Long> bookingIds) {}
