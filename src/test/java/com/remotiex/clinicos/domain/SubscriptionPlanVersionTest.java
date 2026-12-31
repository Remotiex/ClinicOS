package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.SubscriptionPlanTestSamples.*;
import static com.remotiex.clinicos.domain.SubscriptionPlanVersionTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SubscriptionPlanVersionTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(SubscriptionPlanVersion.class);
        SubscriptionPlanVersion subscriptionPlanVersion1 = getSubscriptionPlanVersionSample1();
        SubscriptionPlanVersion subscriptionPlanVersion2 = new SubscriptionPlanVersion();
        assertThat(subscriptionPlanVersion1).isNotEqualTo(subscriptionPlanVersion2);

        subscriptionPlanVersion2.setId(subscriptionPlanVersion1.getId());
        assertThat(subscriptionPlanVersion1).isEqualTo(subscriptionPlanVersion2);

        subscriptionPlanVersion2 = getSubscriptionPlanVersionSample2();
        assertThat(subscriptionPlanVersion1).isNotEqualTo(subscriptionPlanVersion2);
    }

    @Test
    void planTest() {
        SubscriptionPlanVersion subscriptionPlanVersion = getSubscriptionPlanVersionRandomSampleGenerator();
        SubscriptionPlan subscriptionPlanBack = getSubscriptionPlanRandomSampleGenerator();

        subscriptionPlanVersion.setPlan(subscriptionPlanBack);
        assertThat(subscriptionPlanVersion.getPlan()).isEqualTo(subscriptionPlanBack);

        subscriptionPlanVersion.plan(null);
        assertThat(subscriptionPlanVersion.getPlan()).isNull();
    }
}
