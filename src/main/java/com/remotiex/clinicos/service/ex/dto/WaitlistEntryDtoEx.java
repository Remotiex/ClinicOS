package com.remotiex.clinicos.service.ex.dto;

/** Someone waiting for a seat in a full shift, in the order they asked. */
public record WaitlistEntryDtoEx(Long id, Long profileId, String patientName, String patientPhone) {}
