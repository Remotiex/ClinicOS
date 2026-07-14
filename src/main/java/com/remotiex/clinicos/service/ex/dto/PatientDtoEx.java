package com.remotiex.clinicos.service.ex.dto;

import java.util.List;
import java.util.UUID;

/**
 * A patient ACCOUNT (the phone) with its family PROFILES (the people). FR-41: one phone can hold
 * several profiles — a mother booking for her children. History is per profile.
 */
public record PatientDtoEx(Long accountId, String phone, Boolean isBlocked, String blockReason, List<ProfileDtoEx> profiles) {
    public record ProfileDtoEx(Long profileId, String fullName, Integer birthYear, String gender, String fileNumber, UUID clientId) {}
}
