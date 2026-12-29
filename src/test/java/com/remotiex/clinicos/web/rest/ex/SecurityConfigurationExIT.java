package com.remotiex.clinicos.web.rest.ex;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

import com.remotiex.clinicos.IntegrationTest;
import com.remotiex.clinicos.security.AuthoritiesConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

/** Who gets past {@code SecurityConfigurationEx}, whatever the controller then answers. */
@AutoConfigureMockMvc
@IntegrationTest
class SecurityConfigurationExIT {

    @Autowired
    private MockMvc mockMvc;

    /** An empty body reaches the controller and fails validation; an unknown receipt reaches it and isn't found. */
    @ParameterizedTest
    @CsvSource({ "POST,/api/ex/onboarding,400", "POST,/api/ex/auth/login,400", "GET,/api/ex/public/receipts/no-such-token,404" })
    void theAppNeedsNoTokenForSignupLoginAndReceipts(String method, String path, int expected) throws Exception {
        assertThat(anonymous(method, path)).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({
        "GET,/api/admin/ex/clinics",
        "POST,/api/admin/ex/staff-accounts",
        "POST,/api/ex/staff-account/password",
        "POST,/api/register",
        "GET,/api/activate",
        "GET,/api/ex/me",
    })
    void theRestNeedsAToken(String method, String path) throws Exception {
        assertThat(anonymous(method, path)).isEqualTo(401);
    }

    @ParameterizedTest
    @CsvSource({
        "GET,/api/admin/ex/clinics",
        "GET,/api/admin/ex/clinics/1/overview",
        "GET,/api/admin/ex/not-built-yet",
        "POST,/api/admin/ex/staff-accounts",
        "POST,/api/ex/staff-account/password",
        "POST,/api/register",
        "GET,/api/activate",
    })
    void clinicUsersAreRefused(String method, String path) throws Exception {
        int status = mockMvc
            .perform(
                request(HttpMethod.valueOf(method), path)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}")
                    .with(user("clinic-user").authorities(new SimpleGrantedAuthority(AuthoritiesConstants.USER)))
            )
            .andReturn()
            .getResponse()
            .getStatus();
        assertThat(status).isEqualTo(403);
    }

    private int anonymous(String method, String path) throws Exception {
        return mockMvc
            .perform(request(HttpMethod.valueOf(method), path).contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andReturn()
            .getResponse()
            .getStatus();
    }
}
