package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.MemberStatus;
import com.remotiex.clinicos.domain.enumeration.PlanFeature;
import java.util.List;

/** The authenticated caller and their clinic memberships (GET /api/ex/me). */
public record MeDtoEx(Long userProfileId, String fullName, String phone, List<MembershipDtoEx> memberships) {
    /**
     * {@code clinicMemberId} is the caller's own {@code ClinicMember.id} in that clinic. It is what
     * doctor-scoped endpoints key off — e.g. {@code /doctors/{memberId}/settlement}, where a DOCTOR may
     * only read their own. Without it a doctor could never reach their own earnings, since the only
     * other source of member ids ({@code GET /staff}) is owner-only.
     *
     * <p>{@code doctor}: has shifts and prices in this clinic. True for a DOCTOR and for an OWNER who treats patients.
     *
     * <p>{@code setupDone}: a patient can be booked and pay, so the owner needn't be sent to the setup.
     *
     * <p>{@code readOnly}: the clinic hasn't paid for ClinicOS, so changes are refused with a 402.
     */
    public record MembershipDtoEx(
        Long clinicId,
        String clinicName,
        String clinicSlug,
        Long clinicMemberId,
        MemberRole role,
        MemberStatus status,
        boolean doctor,
        boolean setupDone,
        boolean readOnly,
        List<PlanFeature> features
    ) {}
}
