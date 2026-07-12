package com.remotiex.clinicos.service.ex.dto;

/** Result of creating an additional clinic for an already-authenticated owner. */
public record ClinicCreatedDtoEx(Long clinicId, String clinicSlug, Long clinicMemberId) {}
