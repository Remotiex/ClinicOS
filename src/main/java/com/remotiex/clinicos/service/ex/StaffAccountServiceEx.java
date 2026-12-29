package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Authority;
import com.remotiex.clinicos.domain.User;
import com.remotiex.clinicos.repository.AuthorityRepository;
import com.remotiex.clinicos.repository.UserRepository;
import com.remotiex.clinicos.service.ex.dto.StaffAccountCreatedDtoEx;
import com.remotiex.clinicos.service.ex.dto.StaffRoleEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.errors.LoginAlreadyUsedException;
import com.remotiex.clinicos.web.rest.ex.vm.CreateStaffAccountVM;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.CacheManager;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.security.RandomUtil;

/**
 * Accounts of the ClinicOS team. An admin creates one with a temporary password and passes it on; no email is
 * involved. Until its owner picks a new password the account holds only the role's pending authority, so the
 * server refuses it everything else.
 */
@Service
@Transactional
public class StaffAccountServiceEx {

    private static final Logger LOG = LoggerFactory.getLogger(StaffAccountServiceEx.class);

    private static final String ENTITY_NAME = "staffAccount";
    private static final String DEFAULT_LANG_KEY = "ar-ly";

    private final UserRepository userRepository;
    private final AuthorityRepository authorityRepository;
    private final PasswordEncoder passwordEncoder;
    private final CacheManager cacheManager;

    public StaffAccountServiceEx(
        UserRepository userRepository,
        AuthorityRepository authorityRepository,
        PasswordEncoder passwordEncoder,
        CacheManager cacheManager
    ) {
        this.userRepository = userRepository;
        this.authorityRepository = authorityRepository;
        this.passwordEncoder = passwordEncoder;
        this.cacheManager = cacheManager;
    }

    public StaffAccountCreatedDtoEx create(CreateStaffAccountVM vm) {
        String login = vm.login().toLowerCase(Locale.ENGLISH);
        if (userRepository.findOneByLogin(login).isPresent()) {
            throw new LoginAlreadyUsedException();
        }
        String temporaryPassword = RandomUtil.generatePassword();

        User user = new User();
        user.setLogin(login);
        user.setFirstName(vm.name().trim());
        user.setPassword(passwordEncoder.encode(temporaryPassword));
        user.setActivated(true);
        user.setLangKey(DEFAULT_LANG_KEY);
        user.setAuthorities(new HashSet<>(Set.of(authority(vm.role().pendingAuthority()))));
        userRepository.save(user);

        LOG.info("Created staff account '{}' with role {}", login, vm.role());
        return new StaffAccountCreatedDtoEx(login, vm.role(), temporaryPassword);
    }

    /** Replaces the temporary password and turns the pending authority into the real one. */
    public void chooseFirstPassword(String login, String newPassword) {
        // Not the cached lookup, and not the token, which still says "pending" after the password was chosen.
        User user = userRepository.findOneByLogin(login).orElseThrow(() -> new AccessDeniedException("Unknown account"));
        StaffRoleEx role = Arrays.stream(StaffRoleEx.values())
            .filter(r ->
                user
                    .getAuthorities()
                    .stream()
                    .anyMatch(a -> r.pendingAuthority().equals(a.getName()))
            )
            .findFirst()
            .orElseThrow(() -> new AccessDeniedException("The password was already chosen"));
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new BadRequestAlertException("Choose a password other than the temporary one", ENTITY_NAME, "samepassword");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.getAuthorities().removeIf(a -> role.pendingAuthority().equals(a.getName()));
        user.getAuthorities().add(authority(role.authority()));
        userRepository.save(user);
        Objects.requireNonNull(cacheManager.getCache(UserRepository.USERS_BY_LOGIN_CACHE)).evictIfPresent(login);
        LOG.info("Staff account '{}' chose its password", login);
    }

    private Authority authority(String name) {
        return authorityRepository.findById(name).orElseThrow(() -> new IllegalStateException("Missing authority " + name));
    }
}
