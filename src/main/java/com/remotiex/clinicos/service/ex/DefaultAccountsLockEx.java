package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.User;
import com.remotiex.clinicos.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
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
    private final CacheManager caches;

    public DefaultAccountsLockEx(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        @Value("${clinicos.initial-admin-password:}") String initialAdminPassword,
        CacheManager caches
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.initialAdminPassword = initialAdminPassword;
        this.caches = caches;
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
                forget(admin);
                LOG.info("Replaced the default admin password");
            });
        userRepository
            .findOneByLogin("user")
            .filter(user -> user.isActivated() && passwordEncoder.matches("user", user.getPassword()))
            .ifPresent(user -> {
                user.setActivated(false);
                userRepository.save(user);
                forget(user);
                LOG.info("Disabled the default user account");
            });
    }

    /** Redis outlives a restart, so signing in could go by the old password for another hour. */
    private void forget(User account) {
        evict(UserRepository.USERS_BY_LOGIN_CACHE, account.getLogin());
        if (account.getEmail() != null) {
            evict(UserRepository.USERS_BY_EMAIL_CACHE, account.getEmail());
        }
    }

    private void evict(String name, String key) {
        Cache cache = caches.getCache(name);
        if (cache != null) {
            cache.evictIfPresent(key);
        }
    }
}
