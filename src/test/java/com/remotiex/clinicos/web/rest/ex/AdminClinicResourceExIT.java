package com.remotiex.clinicos.web.rest.ex;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.remotiex.clinicos.IntegrationTest;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.enumeration.ConfirmationMode;
import com.remotiex.clinicos.domain.enumeration.FirstVisitFeeScope;
import com.remotiex.clinicos.domain.enumeration.QueuePolicy;
import com.remotiex.clinicos.repository.ex.ClinicRepositoryEx;
import com.remotiex.clinicos.security.AuthoritiesConstants;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** The super-admin clinic search, which runs on MySQL. */
@AutoConfigureMockMvc
@WithMockUser(authorities = AuthoritiesConstants.ADMIN)
@IntegrationTest
@Transactional
class AdminClinicResourceExIT {

    private static final String URL = "/api/admin/ex/clinics";

    @Autowired
    private ClinicRepositoryEx clinicRepositoryEx;

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void initTest() {
        clinicRepositoryEx.saveAndFlush(clinic("Zqx Nile Dental", "zqx-nile", "01099990001"));
        // No phone: a null column must not hide the clinic from a name search.
        clinicRepositoryEx.saveAndFlush(clinic("Zqx Delta Eyes", "zqx-delta", null));
    }

    @Test
    void findsByPartOfTheNameIgnoringCaseNewestFirst() throws Exception {
        mockMvc
            .perform(get(URL).param("query", " zQX "))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].name", contains("Zqx Delta Eyes", "Zqx Nile Dental")));
    }

    @Test
    void findsByPartOfThePhone() throws Exception {
        mockMvc.perform(get(URL).param("query", "9999000")).andExpect(jsonPath("$[*].name", contains("Zqx Nile Dental")));
    }

    @Test
    void returnsNothingWhenNoClinicMatches() throws Exception {
        mockMvc.perform(get(URL).param("query", "zqx-nowhere")).andExpect(status().isOk()).andExpect(jsonPath("$", empty()));
    }

    private static Clinic clinic(String name, String slug, String phone) {
        return new Clinic()
            .name(name)
            .slug(slug)
            .phone(phone)
            .confirmationMode(ConfirmationMode.values()[0])
            .queuePolicy(QueuePolicy.values()[0])
            .firstVisitFeeScope(FirstVisitFeeScope.values()[0])
            .createdAt(Instant.now());
    }
}
