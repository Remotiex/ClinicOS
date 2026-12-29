package com.remotiex.clinicos.web.rest.ex;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.remotiex.clinicos.IntegrationTest;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

/** Staff accounts, end to end with real tokens. */
@AutoConfigureMockMvc
@IntegrationTest
@Transactional
class StaffAccountResourceExIT {

    private static final String CREATE = "/api/admin/ex/staff-accounts";
    private static final String CHOOSE = "/api/ex/staff-account/password";
    private static final String CLINICS = "/api/admin/ex/clinics";
    private static final String NEW_PASSWORD = "a-new-long-password";

    @Autowired
    private ObjectMapper om;

    @Autowired
    private MockMvc mockMvc;

    @ParameterizedTest
    @CsvSource({ "ADMIN,201", "OPS,403", "MANAGEMENT,403" })
    void theRoleStartsOnlyAfterChoosingAPassword(String role, int createStatus) throws Exception {
        // One login per case: a signed-in account stays in the login cache after the test rolls back.
        String login = "staff." + role.toLowerCase(Locale.ENGLISH);
        String temporaryPassword = create("Staff." + role, role);

        String pending = signIn(login, temporaryPassword);
        assertThat(call(get(CLINICS), pending)).isEqualTo(403);
        assertThat(call(get("/api/admin/users"), pending)).isEqualTo(403);
        assertThat(call(json(post(CREATE), staff("staff.two", "OPS")), pending)).isEqualTo(403);

        assertThat(call(json(post(CHOOSE), Map.of("newPassword", NEW_PASSWORD)), pending)).isEqualTo(204);
        assertThat(login(login, temporaryPassword).getStatus()).isEqualTo(401);

        String active = signIn(login, NEW_PASSWORD);
        assertThat(call(get(CLINICS), active)).isEqualTo(200);
        assertThat(call(json(post(CREATE), staff("staff.two", "OPS")), active)).isEqualTo(createStatus);
        mockMvc
            .perform(get("/api/account").header(HttpHeaders.AUTHORIZATION, "Bearer " + active))
            .andExpect(jsonPath("$.authorities.length()").value(1))
            .andExpect(jsonPath("$.authorities[0]").value("ROLE_" + role));

        // The old token still says "pending", but the choice can be made only once.
        assertThat(call(json(post(CHOOSE), Map.of("newPassword", "another-long-password")), pending)).isEqualTo(403);
    }

    @Test
    void refusesTheTemporaryPasswordAndShortOnes() throws Exception {
        String temporaryPassword = create("staff.short", "OPS");
        String pending = signIn("staff.short", temporaryPassword);

        assertThat(call(json(post(CHOOSE), Map.of("newPassword", temporaryPassword)), pending)).isEqualTo(400);
        assertThat(call(json(post(CHOOSE), Map.of("newPassword", "short")), pending)).isEqualTo(400);
        assertThat(call(get(CLINICS), signIn("staff.short", temporaryPassword))).isEqualTo(403);
    }

    @Test
    void refusesALoginInUseWhateverItsCase() throws Exception {
        assertThat(call(json(post(CREATE), staff("ADMIN", "OPS")), signIn("admin", "admin"))).isEqualTo(400);
    }

    @ParameterizedTest
    @ValueSource(strings = { "201099999901", "a b", "me@example.com", "ab" })
    void refusesLoginsThatCouldBeAPhoneNumberOrAreMalformed(String login) throws Exception {
        assertThat(call(json(post(CREATE), staff(login, "OPS")), signIn("admin", "admin"))).isEqualTo(400);
    }

    private String create(String login, String role) throws Exception {
        String body = mockMvc
            .perform(json(post(CREATE), staff(login, role)).header(HttpHeaders.AUTHORIZATION, "Bearer " + signIn("admin", "admin")))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();
        return om.readTree(body).get("temporaryPassword").asText();
    }

    private static Map<String, String> staff(String login, String role) {
        return Map.of("login", login, "name", "Test Staff", "role", role);
    }

    private String signIn(String login, String password) throws Exception {
        MockHttpServletResponse response = login(login, password);
        assertThat(response.getStatus()).isEqualTo(200);
        return om.readTree(response.getContentAsString()).get("id_token").asText();
    }

    private MockHttpServletResponse login(String login, String password) throws Exception {
        return mockMvc
            .perform(json(post("/api/authenticate"), Map.of("username", login, "password", password)))
            .andReturn()
            .getResponse();
    }

    private int call(MockHttpServletRequestBuilder request, String token) throws Exception {
        return mockMvc
            .perform(request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
            .andReturn()
            .getResponse()
            .getStatus();
    }

    private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, Object body) throws Exception {
        return request.contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(body));
    }
}
