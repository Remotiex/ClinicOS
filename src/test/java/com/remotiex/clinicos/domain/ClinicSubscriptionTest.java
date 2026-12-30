package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.ClinicSubscriptionTestSamples.*;
import static com.remotiex.clinicos.domain.ClinicTestSamples.*;
import static com.remotiex.clinicos.domain.SubscriptionPlanTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ClinicSubscriptionTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ClinicSubscription.class);
        ClinicSubscription clinicSubscription1 = getClinicSubscriptionSample1();
        ClinicSubscription clinicSubscription2 = new ClinicSubscription();
        assertThat(clinicSubscription1).isNotEqualTo(clinicSubscription2);

        clinicSubscription2.setId(clinicSubscription1.getId());
        assertThat(clinicSubscription1).isEqualTo(clinicSubscription2);

        clinicSubscription2 = getClinicSubscriptionSample2();
        assertThat(clinicSubscription1).isNotEqualTo(clinicSubscription2);
    }

    @Test
    void clinicTest() {
        ClinicSubscription clinicSubscription = getClinicSubscriptionRandomSampleGenerator();
        Clinic clinicBack = getClinicRandomSampleGenerator();

        clinicSubscription.setClinic(clinicBack);
        assertThat(clinicSubscription.getClinic()).isEqualTo(clinicBack);

        clinicSubscription.clinic(null);
        assertThat(clinicSubscription.getClinic()).isNull();
    }

    @Test
    void planTest() {
        ClinicSubscription clinicSubscription = getClinicSubscriptionRandomSampleGenerator();
        SubscriptionPlan subscriptionPlanBack = getSubscriptionPlanRandomSampleGenerator();

        clinicSubscription.setPlan(subscriptionPlanBack);
        assertThat(clinicSubscription.getPlan()).isEqualTo(subscriptionPlanBack);

        clinicSubscription.plan(null);
        assertThat(clinicSubscription.getPlan()).isNull();
    }

    @Test
    void nextPlanTest() {
        ClinicSubscription clinicSubscription = getClinicSubscriptionRandomSampleGenerator();
        SubscriptionPlan subscriptionPlanBack = getSubscriptionPlanRandomSampleGenerator();

        clinicSubscription.setNextPlan(subscriptionPlanBack);
        assertThat(clinicSubscription.getNextPlan()).isEqualTo(subscriptionPlanBack);

        clinicSubscription.nextPlan(null);
        assertThat(clinicSubscription.getNextPlan()).isNull();
    }
}
