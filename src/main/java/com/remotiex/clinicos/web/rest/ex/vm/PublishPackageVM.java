package com.remotiex.clinicos.web.rest.ex.vm;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * @param revision of the draft that was looked at
 * @param from the first day new clinics get it, or null for now
 */
public record PublishPackageVM(@NotNull Integer revision, LocalDate from) {}
