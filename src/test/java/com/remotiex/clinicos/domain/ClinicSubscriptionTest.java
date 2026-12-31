package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.ClinicSubscriptionTestSamples.*;
import static com.remotiex.clinicos.domain.ClinicTestSamples.*;
import static com.remotiex.clinicos.domain.SubscriptionPlanTestSamples.*;
import static com.remotiex.clinicos.domain.SubscriptionPlanVersionTestSamples.*;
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
    void planVersionTest() {
        ClinicSubscription clinicSubscription = getClinicSubscriptionRandomSampleGenerator();
        SubscriptionPlanVersion subscriptionPlanVersionBack = getSubscriptionPlanVersionRandomSampleGenerator();

        clinicSubscription.setPlanVersion(subscriptionPlanVersionBack);
        assertThat(clinicSubscription.getPlanVersion()).isEqualTo(subscriptionPlanVersionBack);

        clinicSubscription.planVersion(null);
        assertThat(clinicSubscription.getPlanVersion()).isNull();
    }

    @Test
    void nextVersionTest() {
        ClinicSubscription clinicSubscription = getClinicSubscriptionRandomSampleGenerator();
        SubscriptionPlanVersion subscriptionPlanVersionBack = getSubscriptionPlanVersionRandomSampleGenerator();

        clinicSubscription.setNextVersion(subscriptionPlanVersionBack);
        assertThat(clinicSubscription.getNextVersion()).isEqualTo(subscriptionPlanVersionBack);

        clinicSubscription.nextVersion(null);
        assertThat(clinicSubscription.getNextVersion()).isNull();
    }

    @Test
    void wantedPlanTest() {
        ClinicSubscription clinicSubscription = getClinicSubscriptionRandomSampleGenerator();
        SubscriptionPlan subscriptionPlanBack = getSubscriptionPlanRandomSampleGenerator();

        clinicSubscription.setWantedPlan(subscriptionPlanBack);
        assertThat(clinicSubscription.getWantedPlan()).isEqualTo(subscriptionPlanBack);

        clinicSubscription.wantedPlan(null);
        assertThat(clinicSubscription.getWantedPlan()).isNull();
    }
}
