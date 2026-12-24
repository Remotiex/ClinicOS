package com.remotiex.clinicos.service.ex;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.remotiex.clinicos.domain.User;
import com.remotiex.clinicos.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

class DefaultAccountsLockExTest {

    private static final String NEW_PASSWORD = "a-long-new-password";

    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private final UserRepository repository = mock(UserRepository.class);

    @Test
    void replacesDefaultAdminPasswordAndDisablesDefaultUser() {
        User admin = account("admin", "admin");
        User user = account("user", "user");

        new DefaultAccountsLockEx(repository, encoder, NEW_PASSWORD).afterSingletonsInstantiated();

        assertThat(encoder.matches(NEW_PASSWORD, admin.getPassword())).isTrue();
        assertThat(user.isActivated()).isFalse();
    }

    @Test
    void keepsPasswordsThatWereAlreadyChanged() {
        account("admin", "chosen-by-the-admin");
        account("user", "chosen-by-the-user");

        new DefaultAccountsLockEx(repository, encoder, NEW_PASSWORD).afterSingletonsInstantiated();

        verify(repository, never()).save(any());
    }

    @Test
    void refusesToStartWithTheDefaultAdminPassword() {
        account("admin", "admin");
        DefaultAccountsLockEx lock = new DefaultAccountsLockEx(repository, encoder, "");

        assertThatThrownBy(lock::afterSingletonsInstantiated).isInstanceOf(IllegalStateException.class);
    }

    private User account(String login, String password) {
        User account = new User();
        account.setLogin(login);
        account.setPassword(encoder.encode(password));
        account.setActivated(true);
        when(repository.findOneByLogin(login)).thenReturn(Optional.of(account));
        return account;
    }
}
