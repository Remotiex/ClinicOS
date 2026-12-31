package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.ClinicSubscriptionTestSamples.*;
import static com.remotiex.clinicos.domain.SubscriptionInvoiceTestSamples.*;
import static com.remotiex.clinicos.domain.SubscriptionPlanVersionTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SubscriptionInvoiceTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(SubscriptionInvoice.class);
        SubscriptionInvoice subscriptionInvoice1 = getSubscriptionInvoiceSample1();
        SubscriptionInvoice subscriptionInvoice2 = new SubscriptionInvoice();
        assertThat(subscriptionInvoice1).isNotEqualTo(subscriptionInvoice2);

        subscriptionInvoice2.setId(subscriptionInvoice1.getId());
        assertThat(subscriptionInvoice1).isEqualTo(subscriptionInvoice2);

        subscriptionInvoice2 = getSubscriptionInvoiceSample2();
        assertThat(subscriptionInvoice1).isNotEqualTo(subscriptionInvoice2);
    }

    @Test
    void subscriptionTest() {
        SubscriptionInvoice subscriptionInvoice = getSubscriptionInvoiceRandomSampleGenerator();
        ClinicSubscription clinicSubscriptionBack = getClinicSubscriptionRandomSampleGenerator();

        subscriptionInvoice.setSubscription(clinicSubscriptionBack);
        assertThat(subscriptionInvoice.getSubscription()).isEqualTo(clinicSubscriptionBack);

        subscriptionInvoice.subscription(null);
        assertThat(subscriptionInvoice.getSubscription()).isNull();
    }

    @Test
    void planVersionTest() {
        SubscriptionInvoice subscriptionInvoice = getSubscriptionInvoiceRandomSampleGenerator();
        SubscriptionPlanVersion subscriptionPlanVersionBack = getSubscriptionPlanVersionRandomSampleGenerator();

        subscriptionInvoice.setPlanVersion(subscriptionPlanVersionBack);
        assertThat(subscriptionInvoice.getPlanVersion()).isEqualTo(subscriptionPlanVersionBack);

        subscriptionInvoice.planVersion(null);
        assertThat(subscriptionInvoice.getPlanVersion()).isNull();
    }
}
