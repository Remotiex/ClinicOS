package com.remotiex.clinicos.web.rest.ex;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.remotiex.clinicos.IntegrationTest;
import com.remotiex.clinicos.domain.*;
import com.remotiex.clinicos.domain.enumeration.*;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

@AutoConfigureMockMvc
@IntegrationTest
@Transactional
@WithMockUser(ReadOnlyInterceptorExIT.OWNER)
class ReadOnlyInterceptorExIT {

    static final String OWNER = "read-only-it";

    private static final String CLINIC = "/api/ex/clinics/";

    /** Every change a read-only clinic may still make. Anything new is refused until it's added here on purpose. */
    private static final Set<String> ALLOWED = Set.of(
        "PATCH /staff/{memberId}/status",
        "POST /day-close",
        "POST /complaints/{complaintId}/resolve",
        "PUT /notices/{noticeId}/read",
        "PUT /subscription/plan",
        "POST /subscription/invoices/{invoiceId}/checkout",
        "POST /subscription/invoices/{invoiceId}/card-payment",
        "POST /subscription/cards",
        "PUT /subscription/cards/{cardId}/default",
        "DELETE /subscription/cards/{cardId}"
    );

    @Autowired
    private MockMvc mvc;

    @Autowired
    private EntityManager em;

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private RequestMappingHandlerMapping mappings;

    private UserProfile owner;
    private ClinicMember membership;
    private ClinicSubscription subscription;
    private Long clinicId;

    @BeforeEach
    void readOnlyClinic() {
        User user = new User();
        user.setLogin(OWNER);
        user.setPassword("x".repeat(60));
        user.setActivated(true);
        user.setCreatedBy("test");
        em.persist(user);
        owner = new UserProfile().phone("201055500911").fullName("Owner").internalUser(user);
        em.persist(owner);
        clinicId = clinic("read-only-it", SubscriptionStatus.READ_ONLY);
    }

    @Test
    void everyChangeIsRefusedExceptTheAllowedOnes() throws Exception {
        Set<String> let = new TreeSet<>();
        int refused = 0;
        for (var info : mappings.getHandlerMethods().keySet()) {
            for (String path : info.getPatternValues()) {
                if (!path.startsWith(CLINIC + "{")) {
                    continue;
                }
                String rest = path.substring(path.indexOf('}') + 1);
                for (RequestMethod method : info.getMethodsCondition().getMethods()) {
                    if (method == RequestMethod.GET) {
                        continue;
                    }
                    var response = mvc
                        .perform(
                            request(HttpMethod.valueOf(method.name()), CLINIC + clinicId + rest.replaceAll("\\{[^}]+}", "0"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{}")
                        )
                        .andReturn()
                        .getResponse();
                    if (response.getStatus() == 402) {
                        assertThat(response.getContentAsString()).contains("error.subscriptionreadonly");
                        refused++;
                    } else {
                        let.add(method + " " + rest);
                    }
                }
            }
        }
        assertThat(let).containsExactlyInAnyOrderElementsOf(ALLOWED);
        assertThat(refused).isGreaterThan(20);
    }

    @Test
    void readingStillWorksAndTheAppIsTold() throws Exception {
        mvc.perform(get(CLINIC + clinicId + "/services")).andExpect(status().isOk());
        mvc.perform(get(CLINIC + clinicId + "/exports/PATIENTS").param("lang", "en")).andExpect(status().isOk());
        mvc.perform(get("/api/ex/me")).andExpect(jsonPath("$.memberships[*].readOnly", contains(true)));
    }

    @ParameterizedTest
    @EnumSource(value = SubscriptionStatus.class, names = "READ_ONLY", mode = EnumSource.Mode.EXCLUDE)
    void changesWorkInEveryOtherStatus(SubscriptionStatus status) throws Exception {
        subscription.setStatus(status);
        em.flush();
        addService(clinicId, 400); // got as far as checking the empty body
        mvc.perform(get("/api/ex/me")).andExpect(jsonPath("$.memberships[*].readOnly", contains(false)));
    }

    @Test
    void anotherClinicOfTheSameOwnerIsNotAffected() throws Exception {
        Long paid = clinic("read-only-it-2", SubscriptionStatus.ACTIVE);
        addService(paid, 400);
        addService(clinicId, 402);
        mvc.perform(
            post(CLINIC + clinicId + "/copy-from/" + paid)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")
        ).andExpect(status().isPaymentRequired());
    }

    @Test
    void aStrangerIsNotToldThatTheClinicHasNotPaid() throws Exception {
        em.remove(membership);
        em.flush();
        mvc.perform(
            post(CLINIC + clinicId + "/patients")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"phone\":\"01055500912\",\"fullName\":\"Someone\"}")
        ).andExpect(status().isForbidden());
    }

    private void addService(Long clinic, int expected) throws Exception {
        mvc.perform(
            post(CLINIC + clinic + "/services")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")
        ).andExpect(status().is(expected));
    }

    private Long clinic(String slug, SubscriptionStatus status) {
        Clinic clinic = new Clinic()
            .name(slug)
            .slug(slug)
            .confirmationMode(ConfirmationMode.AUTO)
            .queuePolicy(QueuePolicy.STRICT_NUMBER)
            .firstVisitFeeScope(FirstVisitFeeScope.NONE)
            .createdAt(Instant.now());
        em.persist(clinic);
        membership = new ClinicMember().clinic(clinic).role(MemberRole.OWNER).status(MemberStatus.ACTIVE).userProfile(owner);
        em.persist(membership);
        SubscriptionPlanVersion plan = em
            .createQuery("select v from SubscriptionPlanVersion v where v.plan.code = 'SOLO'", SubscriptionPlanVersion.class)
            .getSingleResult();
        LocalDate end = LocalDate.now().minusDays(7);
        subscription = new ClinicSubscription()
            .annualRevenue(BigDecimal.ZERO)
            .clinic(clinic)
            .planVersion(plan)
            .graceDays(7)
            .status(status)
            .agreedPrice(plan.getPrice())
            .coveredUntil(end)
            .billingDay(end.getDayOfMonth())
            .cancelAtPeriodEnd(false);
        em.persist(subscription);
        em.flush();
        return clinic.getId();
    }
}
