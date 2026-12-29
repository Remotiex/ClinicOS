package com.remotiex.clinicos.web.rest.ex.vm;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Every support action needs a reason; the clinic's audit log keeps it. */
public record SupportReasonVM(@NotBlank @Size(max = 200) String reason) {}
