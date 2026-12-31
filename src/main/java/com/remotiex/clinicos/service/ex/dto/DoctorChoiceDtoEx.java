package com.remotiex.clinicos.service.ex.dto;

/** A doctor the desk can give a shift to. Only the owner may read the whole staff list. */
public record DoctorChoiceDtoEx(Long memberId, String fullName) {}
