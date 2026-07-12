package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.MemberStatus;

public record StaffDtoEx(Long memberId, MemberRole role, MemberStatus status, Long userProfileId, String fullName, String phone) {}
