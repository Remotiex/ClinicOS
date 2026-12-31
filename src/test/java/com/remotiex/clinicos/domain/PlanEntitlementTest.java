package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.PlanEntitlementTestSamples.*;
import static com.remotiex.clinicos.domain.SubscriptionPlanVersionTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class PlanEntitlementTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(PlanEntitlement.class);
        PlanEntitlement planEntitlement1 = getPlanEntitlementSample1();
        PlanEntitlement planEntitlement2 = new PlanEntitlement();
        assertThat(planEntitlement1).isNotEqualTo(planEntitlement2);

        planEntitlement2.setId(planEntitlement1.getId());
        assertThat(planEntitlement1).isEqualTo(planEntitlement2);

        planEntitlement2 = getPlanEntitlementSample2();
        assertThat(planEntitlement1).isNotEqualTo(planEntitlement2);
    }

    @Test
    void planVersionTest() {
        PlanEntitlement planEntitlement = getPlanEntitlementRandomSampleGenerator();
        SubscriptionPlanVersion subscriptionPlanVersionBack = getSubscriptionPlanVersionRandomSampleGenerator();

        planEntitlement.setPlanVersion(subscriptionPlanVersionBack);
        assertThat(planEntitlement.getPlanVersion()).isEqualTo(subscriptionPlanVersionBack);

        planEntitlement.planVersion(null);
        assertThat(planEntitlement.getPlanVersion()).isNull();
    }
}
