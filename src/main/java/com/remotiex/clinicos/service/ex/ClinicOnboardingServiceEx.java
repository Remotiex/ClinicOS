package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Authority;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.User;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.domain.enumeration.ConfirmationMode;
import com.remotiex.clinicos.domain.enumeration.FirstVisitFeeScope;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.MemberStatus;
import com.remotiex.clinicos.domain.enumeration.QueuePolicy;
import com.remotiex.clinicos.repository.AuthorityRepository;
import com.remotiex.clinicos.repository.ClinicMemberRepository;
import com.remotiex.clinicos.repository.UserRepository;
import com.remotiex.clinicos.repository.ex.ClinicRepositoryEx;
import com.remotiex.clinicos.repository.ex.UserProfileRepositoryEx;
import com.remotiex.clinicos.repository.search.ClinicMemberSearchRepository;
import com.remotiex.clinicos.repository.search.ClinicSearchRepository;
import com.remotiex.clinicos.repository.search.UserProfileSearchRepository;
import com.remotiex.clinicos.security.AuthoritiesConstants;
import com.remotiex.clinicos.service.ex.dto.ClinicSignupResultEx;
import com.remotiex.clinicos.service.ex.util.PhoneUtilEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.ClinicSignupVM;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Self-serve clinic onboarding. This is the ONE bootstrap flow that creates a tenant, so it runs
 * before any tenant filter applies: it provisions the owner {@link User} + {@link UserProfile},
 * the {@link Clinic}, and the {@link ClinicMember}(OWNER, ACTIVE) that links them, atomically.
 *
 * <p>Verification (OTP) is deferred: the account is created already {@code activated} and the owner
 * logs in via {@code /api/authenticate} with the temporary password until the verify API ships.
 */
@Service
public class ClinicOnboardingServiceEx {

    private static final Logger LOG = LoggerFactory.getLogger(ClinicOnboardingServiceEx.class);
    private static final String OWNER_LANG_KEY = "ar-ly";

    private final UserRepository userRepository;
    private final UserProfileRepositoryEx userProfileRepositoryEx;
    private final ClinicRepositoryEx clinicRepositoryEx;
    private final ClinicMemberRepository clinicMemberRepository;
    private final AuthorityRepository authorityRepository;
    private final PasswordEncoder passwordEncoder;
    private final ClinicSearchRepository clinicSearchRepository;
    private final UserProfileSearchRepository userProfileSearchRepository;
    private final ClinicMemberSearchRepository clinicMemberSearchRepository;

    public ClinicOnboardingServiceEx(
        UserRepository userRepository,
        UserProfileRepositoryEx userProfileRepositoryEx,
        ClinicRepositoryEx clinicRepositoryEx,
        ClinicMemberRepository clinicMemberRepository,
        AuthorityRepository authorityRepository,
        PasswordEncoder passwordEncoder,
        ClinicSearchRepository clinicSearchRepository,
        UserProfileSearchRepository userProfileSearchRepository,
        ClinicMemberSearchRepository clinicMemberSearchRepository
    ) {
        this.userRepository = userRepository;
        this.userProfileRepositoryEx = userProfileRepositoryEx;
        this.clinicRepositoryEx = clinicRepositoryEx;
        this.clinicMemberRepository = clinicMemberRepository;
        this.authorityRepository = authorityRepository;
        this.passwordEncoder = passwordEncoder;
        this.clinicSearchRepository = clinicSearchRepository;
        this.userProfileSearchRepository = userProfileSearchRepository;
        this.clinicMemberSearchRepository = clinicMemberSearchRepository;
    }

    @Transactional
    public ClinicSignupResultEx signup(ClinicSignupVM vm) {
        String login = PhoneUtilEx.normalizeEgyptianMobile(vm.getOwnerPhone());

        if (userRepository.findOneByLogin(login).isPresent() || userProfileRepositoryEx.existsByPhone(login)) {
            throw new BadRequestAlertException("Phone number already registered", "clinicOnboarding", "phoneexists");
        }

        // 1. Owner login (JHipster built-in User). Verification skipped for now -> activated = true.
        User user = new User();
        user.setLogin(login);
        user.setPassword(passwordEncoder.encode(vm.getPassword()));
        user.setFirstName(vm.getOwnerFullName());
        user.setActivated(true);
        user.setLangKey(OWNER_LANG_KEY);
        Authority userAuthority = authorityRepository
            .findById(AuthoritiesConstants.USER)
            .orElseThrow(() -> new IllegalStateException("Missing authority " + AuthoritiesConstants.USER));
        Set<Authority> authorities = new HashSet<>();
        authorities.add(userAuthority);
        user.setAuthorities(authorities);
        userRepository.save(user);

        // 2. Domain profile (phone stored in canonical form, matching the login).
        UserProfile profile = new UserProfile().phone(login).fullName(vm.getOwnerFullName()).internalUser(user);
        userProfileRepositoryEx.save(profile);

        // 3. The tenant.
        Clinic clinic = new Clinic()
            .name(vm.getClinicName())
            .slug(generateUniqueSlug(vm.getClinicName()))
            .specialty(vm.getSpecialty())
            .address(vm.getAddress())
            .phone(vm.getClinicPhone())
            .whatsappNumber(vm.getWhatsappNumber())
            .confirmationMode(vm.getConfirmationMode() != null ? vm.getConfirmationMode() : ConfirmationMode.APPROVAL)
            .queuePolicy(vm.getQueuePolicy() != null ? vm.getQueuePolicy() : QueuePolicy.STRICT_NUMBER)
            .firstVisitFeeScope(FirstVisitFeeScope.NONE)
            .pendingTtlMinutes(120);
        clinicRepositoryEx.save(clinic);

        // 4. Owner membership (this is what future requests resolve tenant + role from).
        ClinicMember member = new ClinicMember()
            .role(MemberRole.OWNER)
            .status(MemberStatus.ACTIVE)
            .clinic(clinic)
            .userProfile(profile);
        clinicMemberRepository.save(member);

        // 5. Index into Elasticsearch AFTER commit — index() is @Async and re-fetches by id, so the
        //    rows must be visible to the async thread (they aren't until the tx commits).
        final Clinic indexedClinic = clinic;
        final UserProfile indexedProfile = profile;
        final ClinicMember indexedMember = member;
        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    clinicSearchRepository.index(indexedClinic);
                    userProfileSearchRepository.index(indexedProfile);
                    clinicMemberSearchRepository.index(indexedMember);
                }
            }
        );

        LOG.info("Onboarded clinic {} (slug={}) with owner {}", clinic.getId(), clinic.getSlug(), login);
        return new ClinicSignupResultEx(clinic.getId(), clinic.getSlug(), login, profile.getId(), member.getId());
    }

    /** Slugify the clinic name; falls back to "clinic" for non-latin (e.g. Arabic) names, then de-dupes. */
    private String generateUniqueSlug(String name) {
        String base = slugify(name);
        if (base.isBlank()) {
            base = "clinic";
        }
        String slug = base;
        int suffix = 1;
        while (clinicRepositoryEx.existsBySlug(slug)) {
            suffix++;
            slug = base + "-" + suffix;
        }
        return slug;
    }

    private String slugify(String value) {
        return value
            .toLowerCase(Locale.ROOT)
            .trim()
            .replaceAll("[^a-z0-9\\s-]", "")
            .replaceAll("\\s+", "-")
            .replaceAll("-{2,}", "-")
            .replaceAll("^-|-$", "");
    }
}
