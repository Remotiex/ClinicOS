package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.MemberStatus;
import java.util.List;

/** The authenticated caller and their clinic memberships (GET /api/ex/me). */
public record MeDtoEx(Long userProfileId, String fullName, String phone, List<MembershipDtoEx> memberships) {
    public record MembershipDtoEx(Long clinicId, String clinicName, String clinicSlug, MemberRole role, MemberStatus status) {}
}
