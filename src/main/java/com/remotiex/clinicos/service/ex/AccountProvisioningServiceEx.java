package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Authority;
import com.remotiex.clinicos.domain.User;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.repository.AuthorityRepository;
import com.remotiex.clinicos.repository.UserRepository;
import com.remotiex.clinicos.repository.ex.UserProfileRepositoryEx;
import com.remotiex.clinicos.repository.search.UserProfileSearchRepository;
import com.remotiex.clinicos.security.AuthoritiesConstants;
import com.remotiex.clinicos.service.ex.util.PhoneUtilEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import tech.jhipster.security.RandomUtil;

/**
 * Creates a login-capable account: a JHipster {@link User} (login = canonical phone, temp password,
 * already {@code activated} since OTP is deferred) plus its domain {@link UserProfile}. Shared by
 * owner signup and staff onboarding so the rules (phone normalization, duplicate checks, ROLE_USER,
 * indexing) live in one place.
 */
@Service
public class AccountProvisioningServiceEx {

    private static final String DEFAULT_LANG_KEY = "ar-ly";

    private final UserRepository userRepository;
    private final UserProfileRepositoryEx userProfileRepositoryEx;
    private final AuthorityRepository authorityRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserProfileSearchRepository userProfileSearchRepository;
    private final AfterCommitExecutorEx afterCommit;

    public AccountProvisioningServiceEx(
        UserRepository userRepository,
        UserProfileRepositoryEx userProfileRepositoryEx,
        AuthorityRepository authorityRepository,
        PasswordEncoder passwordEncoder,
        UserProfileSearchRepository userProfileSearchRepository,
        AfterCommitExecutorEx afterCommit
    ) {
        this.userRepository = userRepository;
        this.userProfileRepositoryEx = userProfileRepositoryEx;
        this.authorityRepository = authorityRepository;
        this.passwordEncoder = passwordEncoder;
        this.userProfileSearchRepository = userProfileSearchRepository;
        this.afterCommit = afterCommit;
    }

    /**
     * @return the persisted {@link UserProfile} (with its {@link User}).
     * @throws BadRequestAlertException if the phone is invalid or already registered.
     */
    public UserProfile provision(String fullName, String rawPhone, String password) {
        String login = PhoneUtilEx.normalizeEgyptianMobile(rawPhone);
        if (userRepository.findOneByLogin(login).isPresent() || userProfileRepositoryEx.existsByPhone(login)) {
            throw new BadRequestAlertException("Phone number already registered", "accountProvisioning", "phoneexists");
        }

        User user = new User();
        user.setLogin(login);
        user.setPassword(passwordEncoder.encode(password));
        user.setFirstName(fullName);
        user.setActivated(true);
        user.setLangKey(DEFAULT_LANG_KEY);
        Authority userAuthority = authorityRepository
            .findById(AuthoritiesConstants.USER)
            .orElseThrow(() -> new IllegalStateException("Missing authority " + AuthoritiesConstants.USER));
        Set<Authority> authorities = new HashSet<>();
        authorities.add(userAuthority);
        user.setAuthorities(authorities);
        userRepository.save(user);

        UserProfile profile = new UserProfile().phone(login).fullName(fullName).internalUser(user);
        userProfileRepositoryEx.save(profile);

        afterCommit.run(() -> userProfileSearchRepository.index(profile));
        return profile;
    }

    /**
     * A person can hold roles at many clinics under one account (FR-55). When onboarding a phone
     * number that already has an account (e.g. a doctor who already works at another clinic the
     * caller manages), attach that existing profile instead of rejecting the phone as a duplicate.
     *
     * @return the resolved {@link UserProfile} plus a generated temp password when a new account was
     *     created ({@code tempPassword} is {@code null} when an existing account was attached — it
     *     already has one).
     */
    public ProvisionOrAttachResult provisionOrAttach(String fullName, String rawPhone) {
        String login = PhoneUtilEx.normalizeEgyptianMobile(rawPhone);
        Optional<UserProfile> existing = userProfileRepositoryEx.findOneByPhone(login);
        if (existing.isPresent()) {
            return new ProvisionOrAttachResult(existing.orElseThrow(), null, false);
        }
        String tempPassword = RandomUtil.generatePassword();
        UserProfile profile = provision(fullName, login, tempPassword);
        return new ProvisionOrAttachResult(profile, tempPassword, true);
    }

    public record ProvisionOrAttachResult(UserProfile profile, String tempPassword, boolean created) {}
}
