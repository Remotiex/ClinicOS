package com.remotiex.clinicos.web.rest.ex.vm;

import jakarta.validation.constraints.Pattern;

/** Versions such as 1.3.0, or null to leave that check out. */
public record AppReleaseVM(
    @Pattern(regexp = "\\d{1,4}\\.\\d{1,4}\\.\\d{1,4}") String oldestVersion,
    @Pattern(regexp = "\\d{1,4}\\.\\d{1,4}\\.\\d{1,4}") String newestVersion
) {}
