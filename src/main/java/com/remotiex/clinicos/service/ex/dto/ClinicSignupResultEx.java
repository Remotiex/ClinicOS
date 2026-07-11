package com.remotiex.clinicos.service.ex.dto;

/**
 * Result of a successful clinic owner signup. The password is never echoed back; the client obtains
 * a JWT by calling {@code POST /api/authenticate} with {@code { username: login, password }}.
 */
public record ClinicSignupResultEx(Long clinicId, String clinicSlug, String login, Long userProfileId, Long clinicMemberId) {}
