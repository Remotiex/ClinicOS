package com.remotiex.clinicos.web.rest.ex;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

import com.remotiex.clinicos.IntegrationTest;
import com.remotiex.clinicos.security.AuthoritiesConstants;
import com.remotiex.clinicos.security.ex.AuthoritiesConstantsEx;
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
        "GET,/api/admin/ex/clinics/1/activity",
        "GET,/api/admin/ex/clinics/1/audit",
        "GET,/api/admin/ex/clinics/1/subscription",
        "POST,/api/admin/ex/clinics/1/subscription/invoices/1/payment",
        "GET,/api/admin/ex/packages",
        "PUT,/api/admin/ex/features/BRANCH_MANAGER",
        "GET,/api/admin/ex/dashboard",
        "GET,/api/admin/ex/attention",
        "GET,/api/admin/ex/messages",
        "GET,/api/admin/ex/notices",
        "POST,/api/admin/ex/notices",
        "POST,/api/admin/ex/clinics/1/staff/1/password-reset",
        "PUT,/api/admin/ex/clinics/1/staff/1/status",
        "GET,/api/admin/ex/not-built-yet",
        "POST,/api/admin/ex/staff-accounts",
        "POST,/api/ex/staff-account/password",
        "POST,/api/register",
        "GET,/api/activate",
    })
    void clinicUsersAreRefused(String method, String path) throws Exception {
        assertThat(as(AuthoritiesConstants.USER, method, path)).isEqualTo(403);
    }

    /** 403: refused. Anything else got past the access rules, here to an unknown clinic or an empty body. */
    @ParameterizedTest
    @CsvSource({
        "GET,/api/admin/ex/clinics,200,200,200",
        "GET,/api/admin/ex/clinics/0/overview,404,404,404",
        "GET,/api/admin/ex/clinics/0/activity,404,404,404",
        "GET,/api/admin/ex/clinics/0/audit,404,404,403",
        "GET,/api/admin/ex/clinics/0/subscription,404,404,404",
        "PUT,/api/admin/ex/clinics/0/subscription/plan,400,400,403",
        "POST,/api/admin/ex/clinics/0/subscription/trial,400,400,403",
        "POST,/api/admin/ex/clinics/0/subscription/comp,400,400,403",
        "POST,/api/admin/ex/clinics/0/subscription/cancel,400,400,403",
        "POST,/api/admin/ex/clinics/0/subscription/resume,400,400,403",
        "POST,/api/admin/ex/clinics/0/subscription/invoices,400,400,403",
        "POST,/api/admin/ex/clinics/0/subscription/invoices/0/void,400,400,403",
        "POST,/api/admin/ex/clinics/0/subscription/invoices/0/payment,400,400,403",
        "POST,/api/admin/ex/clinics/0/subscription/exceptions,400,400,403",
        "POST,/api/admin/ex/clinics/0/subscription/exceptions/0/end,400,400,403",
        "GET,/api/admin/ex/packages,200,200,200",
        "POST,/api/admin/ex/packages,400,403,403",
        "GET,/api/admin/ex/packages/0,404,404,404",
        "PUT,/api/admin/ex/packages/0/draft,400,403,403",
        "DELETE,/api/admin/ex/packages/0/draft?revision=1,404,403,403",
        "POST,/api/admin/ex/packages/0/publish,400,403,403",
        "POST,/api/admin/ex/packages/0/withdraw,404,403,403",
        "PUT,/api/admin/ex/packages/0/sale,400,403,403",
        "GET,/api/admin/ex/packages/0/moves,404,404,404",
        "POST,/api/admin/ex/packages/0/moves,400,403,403",
        "DELETE,/api/admin/ex/packages/0/moves/0,404,403,403",
        "GET,/api/admin/ex/features,200,200,200",
        "PUT,/api/admin/ex/features/BRANCH_MANAGER,400,403,403",
        "GET,/api/admin/ex/app-releases,200,200,200",
        "PUT,/api/admin/ex/app-releases/PLAYSTATION,400,403,403",
        "GET,/api/admin/ex/subscription-settings,200,200,200",
        "PUT,/api/admin/ex/subscription-settings,400,403,403",
        "GET,/api/admin/ex/dashboard,200,403,200",
        "GET,/api/admin/ex/attention,200,200,403",
        "GET,/api/admin/ex/messages,200,200,403",
        "GET,/api/admin/ex/notices,200,200,403",
        "POST,/api/admin/ex/notices,400,400,403",
        "POST,/api/admin/ex/notices/0/withdraw,404,404,403",
        "POST,/api/admin/ex/clinics/0/staff/0/password-reset,400,400,403",
        "PUT,/api/admin/ex/clinics/0/staff/0/status,400,400,403",
        "POST,/api/admin/ex/staff-accounts,400,403,403",
        "GET,/api/admin/ex/not-built-yet,404,403,403",
        "GET,/api/admin/users,200,403,403",
    })
    void eachTeamRoleReachesItsOwnPages(String method, String path, int admin, int ops, int management) throws Exception {
        assertThat(as(AuthoritiesConstants.ADMIN, method, path))
            .as("admin")
            .isEqualTo(admin);
        assertThat(as(AuthoritiesConstantsEx.OPS, method, path))
            .as("operations")
            .isEqualTo(ops);
        assertThat(as(AuthoritiesConstantsEx.MANAGEMENT, method, path))
            .as("management")
            .isEqualTo(management);
    }

    private int as(String authority, String method, String path) throws Exception {
        return mockMvc
            .perform(
                request(HttpMethod.valueOf(method), path)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}")
                    .with(user("someone").authorities(new SimpleGrantedAuthority(authority)))
            )
            .andReturn()
            .getResponse()
            .getStatus();
    }

    private int anonymous(String method, String path) throws Exception {
        return mockMvc
            .perform(request(HttpMethod.valueOf(method), path).contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andReturn()
            .getResponse()
            .getStatus();
    }
}
