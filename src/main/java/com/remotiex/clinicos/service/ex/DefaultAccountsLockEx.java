package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * JHipster seeds the accounts admin/admin and user/user in every database. In production this replaces the
 * admin password and disables "user", before the web server accepts its first request. It only acts while an
 * account still has its default password, so later changes are kept.
 */
@Component
@Profile("prod")
public class DefaultAccountsLockEx implements SmartInitializingSingleton {

    private static final Logger LOG = LoggerFactory.getLogger(DefaultAccountsLockEx.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String initialAdminPassword;

    public DefaultAccountsLockEx(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        @Value("${clinicos.initial-admin-password:}") String initialAdminPassword
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.initialAdminPassword = initialAdminPassword;
    }

    @Override
    public void afterSingletonsInstantiated() {
        userRepository
            .findOneByLogin("admin")
            .filter(admin -> admin.isActivated() && passwordEncoder.matches("admin", admin.getPassword()))
            .ifPresent(admin -> {
                if (initialAdminPassword.length() < 12) {
                    throw new IllegalStateException(
                        "The admin account still has its default password. Set CLINICOS_INITIAL_ADMIN_PASSWORD (12+ characters)."
                    );
                }
                admin.setPassword(passwordEncoder.encode(initialAdminPassword));
                userRepository.save(admin);
                LOG.info("Replaced the default admin password");
            });
        userRepository
            .findOneByLogin("user")
            .filter(user -> user.isActivated() && passwordEncoder.matches("user", user.getPassword()))
            .ifPresent(user -> {
                user.setActivated(false);
                userRepository.save(user);
                LOG.info("Disabled the default user account");
            });
    }
}
