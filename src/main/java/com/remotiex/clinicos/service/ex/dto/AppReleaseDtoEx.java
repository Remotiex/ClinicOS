package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.AppPlatform;

/** Versions such as 1.3.0, or null while that check is off. */
public record AppReleaseDtoEx(AppPlatform platform, String oldestVersion, String newestVersion) {}
