package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.ClinicSubscriptionTestSamples.*;
import static com.remotiex.clinicos.domain.SubscriptionEventTestSamples.*;
import static com.remotiex.clinicos.domain.SubscriptionPlanVersionTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SubscriptionEventTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(SubscriptionEvent.class);
        SubscriptionEvent subscriptionEvent1 = getSubscriptionEventSample1();
        SubscriptionEvent subscriptionEvent2 = new SubscriptionEvent();
        assertThat(subscriptionEvent1).isNotEqualTo(subscriptionEvent2);

        subscriptionEvent2.setId(subscriptionEvent1.getId());
        assertThat(subscriptionEvent1).isEqualTo(subscriptionEvent2);

        subscriptionEvent2 = getSubscriptionEventSample2();
        assertThat(subscriptionEvent1).isNotEqualTo(subscriptionEvent2);
    }

    @Test
    void subscriptionTest() {
        SubscriptionEvent subscriptionEvent = getSubscriptionEventRandomSampleGenerator();
        ClinicSubscription clinicSubscriptionBack = getClinicSubscriptionRandomSampleGenerator();

        subscriptionEvent.setSubscription(clinicSubscriptionBack);
        assertThat(subscriptionEvent.getSubscription()).isEqualTo(clinicSubscriptionBack);

        subscriptionEvent.subscription(null);
        assertThat(subscriptionEvent.getSubscription()).isNull();
    }

    @Test
    void planVersionTest() {
        SubscriptionEvent subscriptionEvent = getSubscriptionEventRandomSampleGenerator();
        SubscriptionPlanVersion subscriptionPlanVersionBack = getSubscriptionPlanVersionRandomSampleGenerator();

        subscriptionEvent.setPlanVersion(subscriptionPlanVersionBack);
        assertThat(subscriptionEvent.getPlanVersion()).isEqualTo(subscriptionPlanVersionBack);

        subscriptionEvent.planVersion(null);
        assertThat(subscriptionEvent.getPlanVersion()).isNull();
    }
}
