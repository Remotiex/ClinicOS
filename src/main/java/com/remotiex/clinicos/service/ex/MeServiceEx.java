package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.domain.enumeration.SubscriptionStatus;
import com.remotiex.clinicos.repository.ex.ClinicMemberRepositoryEx;
import com.remotiex.clinicos.repository.ex.ClinicSubscriptionRepositoryEx;
import com.remotiex.clinicos.repository.ex.SetupProgressRepositoryEx;
import com.remotiex.clinicos.service.ex.dto.MeDtoEx;
import com.remotiex.clinicos.service.ex.dto.MeDtoEx.MembershipDtoEx;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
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
    private final ClinicSubscriptionRepositoryEx subscriptions;
    private final SetupProgressRepositoryEx setup;

    public MeServiceEx(
        TenantContextEx tenant,
        ClinicMemberRepositoryEx clinicMemberRepositoryEx,
        ClinicSubscriptionRepositoryEx subscriptions,
        SetupProgressRepositoryEx setup
    ) {
        this.setup = setup;
        this.tenant = tenant;
        this.clinicMemberRepositoryEx = clinicMemberRepositoryEx;
        this.subscriptions = subscriptions;
    }

    public MeDtoEx me() {
        UserProfile profile = tenant.currentProfile();
        List<ClinicMember> members = clinicMemberRepositoryEx.findByUserProfile_IdOrderByIdAsc(profile.getId());
        List<Long> clinicIds = members
            .stream()
            .map(m -> m.getClinic().getId())
            .toList();
        Set<Long> ready = Set.copyOf(setup.readyOf(clinicIds));
        Set<Long> readOnly = subscriptions
            .findByClinic_IdIn(clinicIds)
            .stream()
            .filter(s -> s.getStatus() == SubscriptionStatus.READ_ONLY)
            .map(s -> s.getClinic().getId())
            .collect(Collectors.toSet());
        var memberships = members
            .stream()
            .map(m -> {
                Clinic c = m.getClinic();
                return new MembershipDtoEx(
                    c.getId(),
                    c.getName(),
                    c.getSlug(),
                    m.getId(),
                    m.getRole(),
                    m.getStatus(),
                    DoctorRulesEx.isDoctor(m),
                    ready.contains(c.getId()),
                    readOnly.contains(c.getId())
                );
            })
            .toList();
        return new MeDtoEx(profile.getId(), profile.getFullName(), profile.getPhone(), memberships);
    }
}
