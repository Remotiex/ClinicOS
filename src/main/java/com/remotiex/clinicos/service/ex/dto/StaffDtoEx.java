package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.MemberStatus;

/** @param doctor has shifts and prices: a DOCTOR, or an OWNER who treats patients */
public record StaffDtoEx(
    Long memberId,
    MemberRole role,
    MemberStatus status,
    Long userProfileId,
    String fullName,
    String phone,
    boolean doctor
) {}
