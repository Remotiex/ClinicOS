package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.domain.enumeration.ConfirmationMode;
import com.remotiex.clinicos.domain.enumeration.FirstVisitFeeScope;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.MemberStatus;
import com.remotiex.clinicos.domain.enumeration.QueuePolicy;
import com.remotiex.clinicos.repository.ClinicMemberRepository;
import com.remotiex.clinicos.repository.ex.ClinicRepositoryEx;
import com.remotiex.clinicos.repository.search.ClinicMemberSearchRepository;
import com.remotiex.clinicos.repository.search.ClinicSearchRepository;
import com.remotiex.clinicos.service.ex.dto.ClinicCreatedDtoEx;
import com.remotiex.clinicos.service.ex.dto.ClinicSignupResultEx;
import com.remotiex.clinicos.service.ex.util.SlugUtilEx;
import com.remotiex.clinicos.web.rest.ex.vm.AddClinicVM;
import com.remotiex.clinicos.web.rest.ex.vm.ClinicSignupVM;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Clinic provisioning. Two entry points share one clinic-creation path:
 * <ul>
 *   <li>{@link #signup} — public bootstrap: provisions a NEW owner account + first clinic.</li>
 *   <li>{@link #addClinicForCurrentUser} — authenticated: adds another clinic (branch) under the
 *       CURRENT owner's existing account.</li>
 * </ul>
 * Every later setup endpoint authorizes against the resulting OWNER membership via {@link TenantContextEx}.
 */
@Service
public class ClinicOnboardingServiceEx {

    private static final Logger LOG = LoggerFactory.getLogger(ClinicOnboardingServiceEx.class);

    private final AccountProvisioningServiceEx accountProvisioning;
    private final TenantContextEx tenant;
    private final ClinicRepositoryEx clinicRepositoryEx;
    private final ClinicMemberRepository clinicMemberRepository;
    private final ClinicSearchRepository clinicSearchRepository;
    private final ClinicMemberSearchRepository clinicMemberSearchRepository;
    private final AfterCommitExecutorEx afterCommit;

    public ClinicOnboardingServiceEx(
        AccountProvisioningServiceEx accountProvisioning,
        TenantContextEx tenant,
        ClinicRepositoryEx clinicRepositoryEx,
        ClinicMemberRepository clinicMemberRepository,
        ClinicSearchRepository clinicSearchRepository,
        ClinicMemberSearchRepository clinicMemberSearchRepository,
        AfterCommitExecutorEx afterCommit
    ) {
        this.accountProvisioning = accountProvisioning;
        this.tenant = tenant;
        this.clinicRepositoryEx = clinicRepositoryEx;
        this.clinicMemberRepository = clinicMemberRepository;
        this.clinicSearchRepository = clinicSearchRepository;
        this.clinicMemberSearchRepository = clinicMemberSearchRepository;
        this.afterCommit = afterCommit;
    }

    /** Public signup: new owner account + first clinic. */
    @Transactional
    public ClinicSignupResultEx signup(ClinicSignupVM vm) {
        UserProfile profile = accountProvisioning.provision(vm.getOwnerFullName(), vm.getOwnerPhone(), vm.getPassword());
        ClinicMember member = createClinicWithOwner(
            profile,
            vm.getClinicName(),
            vm.getSpecialty(),
            vm.getAddress(),
            vm.getClinicPhone(),
            vm.getWhatsappNumber(),
            vm.getConfirmationMode(),
            vm.getQueuePolicy()
        );
        Clinic clinic = member.getClinic();
        LOG.info("Onboarded clinic {} (slug={}) with new owner {}", clinic.getId(), clinic.getSlug(), profile.getPhone());
        return new ClinicSignupResultEx(clinic.getId(), clinic.getSlug(), profile.getPhone(), profile.getId(), member.getId());
    }

    /** Authenticated: add another clinic (branch) owned by the current user. */
    @Transactional
    public ClinicCreatedDtoEx addClinicForCurrentUser(AddClinicVM vm) {
        UserProfile profile = tenant.currentProfile();
        ClinicMember member = createClinicWithOwner(
            profile,
            vm.getName(),
            vm.getSpecialty(),
            vm.getAddress(),
            vm.getClinicPhone(),
            vm.getWhatsappNumber(),
            vm.getConfirmationMode(),
            vm.getQueuePolicy()
        );
        Clinic clinic = member.getClinic();
        LOG.info("Owner {} added clinic {} (slug={})", profile.getPhone(), clinic.getId(), clinic.getSlug());
        return new ClinicCreatedDtoEx(clinic.getId(), clinic.getSlug(), member.getId());
    }

    /** Shared: create a Clinic + its OWNER membership for the given profile, then index both. */
    private ClinicMember createClinicWithOwner(
        UserProfile owner,
        String name,
        String specialty,
        String address,
        String phone,
        String whatsappNumber,
        ConfirmationMode confirmationMode,
        QueuePolicy queuePolicy
    ) {
        Clinic clinic = new Clinic()
            .name(name)
            .slug(SlugUtilEx.generateUniqueSlug(name, clinicRepositoryEx::existsBySlug))
            .specialty(specialty)
            .address(address)
            .phone(phone)
            .whatsappNumber(whatsappNumber)
            .confirmationMode(confirmationMode != null ? confirmationMode : ConfirmationMode.APPROVAL)
            .queuePolicy(queuePolicy != null ? queuePolicy : QueuePolicy.STRICT_NUMBER)
            .firstVisitFeeScope(FirstVisitFeeScope.NONE)
            .pendingTtlMinutes(120);
        clinicRepositoryEx.save(clinic);

        ClinicMember member = new ClinicMember()
            .role(MemberRole.OWNER)
            .status(MemberStatus.ACTIVE)
            .clinic(clinic)
            .userProfile(owner);
        clinicMemberRepository.save(member);

        afterCommit.run(() -> {
            clinicSearchRepository.index(clinic);
            clinicMemberSearchRepository.index(member);
        });
        return member;
    }
}
