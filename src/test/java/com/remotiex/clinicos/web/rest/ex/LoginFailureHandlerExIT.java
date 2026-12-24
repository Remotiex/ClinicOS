package com.remotiex.clinicos.web.rest.ex;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.remotiex.clinicos.IntegrationTest;
import com.remotiex.clinicos.domain.User;
import com.remotiex.clinicos.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@AutoConfigureMockMvc
@IntegrationTest
@Transactional
class LoginFailureHandlerExIT {

    private static final String ACTIVE = "0109999990";
    private static final String PHONE_LOGIN = "/api/ex/auth/login";
    private static final String ADMIN_LOGIN = "/api/authenticate";

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void createAccounts() {
        createUser("2" + ACTIVE + "1", true);
        createUser("2" + ACTIVE + "2", false);
    }

    @Test
    void phoneLoginGivesTheSameAnswerWhateverTheAccount() throws Exception {
        String wrongPassword = attempt(PHONE_LOGIN, "phone", ACTIVE + "1", "wrong-password");

        assertThat(wrongPassword).startsWith("401 ").contains("Bad credentials");
        assertThat(attempt(PHONE_LOGIN, "phone", ACTIVE + "3", "wrong-password"))
            .as("unknown number")
            .isEqualTo(wrongPassword);
        assertThat(attempt(PHONE_LOGIN, "phone", ACTIVE + "2", "right-password"))
            .as("deactivated")
            .isEqualTo(wrongPassword);
    }

    @Test
    void adminLoginGivesTheSameAnswerWhateverTheAccount() throws Exception {
        String wrongPassword = attempt(ADMIN_LOGIN, "username", "2" + ACTIVE + "1", "wrong-password");

        assertThat(wrongPassword).startsWith("401 ").contains("Bad credentials");
        assertThat(attempt(ADMIN_LOGIN, "username", "nobody", "wrong-password"))
            .as("unknown login")
            .isEqualTo(wrongPassword);
        assertThat(attempt(ADMIN_LOGIN, "username", "nobody@example.com", "wrong-password"))
            .as("unknown email")
            .isEqualTo(wrongPassword);
        assertThat(attempt(ADMIN_LOGIN, "username", "2" + ACTIVE + "2", "right-password"))
            .as("deactivated")
            .isEqualTo(wrongPassword);
    }

    @Test
    void theRightPasswordStillWorks() throws Exception {
        assertThat(attempt(PHONE_LOGIN, "phone", ACTIVE + "1", "right-password"))
            .startsWith("200 ")
            .contains("id_token");
    }

    private String attempt(String url, String loginField, String login, String password) throws Exception {
        String body = "{\"%s\":\"%s\",\"password\":\"%s\"}".formatted(loginField, login, password);
        var response = mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body)).andReturn().getResponse();
        return response.getStatus() + " " + response.getContentAsString();
    }

    private void createUser(String login, boolean activated) {
        User user = new User();
        user.setLogin(login);
        user.setEmail(login + "@example.com");
        user.setActivated(activated);
        user.setPassword(passwordEncoder.encode("right-password"));
        userRepository.saveAndFlush(user);
    }
}
