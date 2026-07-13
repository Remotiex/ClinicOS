package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.repository.ex.ClinicMemberRepositoryEx;
import com.remotiex.clinicos.service.ex.dto.MeDtoEx;
import com.remotiex.clinicos.service.ex.dto.MeDtoEx.MembershipDtoEx;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * "Who am I" for the current JWT: the caller's profile plus every clinic they belong to (with role).
 * Lets a returning owner (whose token carries no clinic claim) discover their {@code clinicId} before
 * calling the clinic-scoped setup endpoints.
 */
@Service
@Transactional(readOnly = true)
public class MeServiceEx {

    private final TenantContextEx tenant;
    private final ClinicMemberRepositoryEx clinicMemberRepositoryEx;

    public MeServiceEx(TenantContextEx tenant, ClinicMemberRepositoryEx clinicMemberRepositoryEx) {
        this.tenant = tenant;
        this.clinicMemberRepositoryEx = clinicMemberRepositoryEx;
    }

    public MeDtoEx me() {
        UserProfile profile = tenant.currentProfile();
        var memberships = clinicMemberRepositoryEx
            .findByUserProfile_IdOrderByIdAsc(profile.getId())
            .stream()
            .map(m -> {
                Clinic c = m.getClinic();
                return new MembershipDtoEx(c.getId(), c.getName(), c.getSlug(), m.getId(), m.getRole(), m.getStatus());
            })
            .toList();
        return new MeDtoEx(profile.getId(), profile.getFullName(), profile.getPhone(), memberships);
    }
}
