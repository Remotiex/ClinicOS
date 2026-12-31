package com.remotiex.clinicos.web.rest.ex.vm;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;

/** @param versionId the version on sale that the admin looked at */
public record MoveClinicsVM(@NotNull Long versionId, @NotEmpty Set<@NotNull Long> clinicIds, @NotBlank @Size(max = 200) String reason) {}
