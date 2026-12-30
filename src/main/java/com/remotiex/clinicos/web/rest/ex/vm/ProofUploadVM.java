package com.remotiex.clinicos.web.rest.ex.vm;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/** A picture about to be uploaded, at most 5 MB. */
public record ProofUploadVM(@NotBlank String contentType, @Min(1) @Max(5 * 1024 * 1024) long bytes) {}
