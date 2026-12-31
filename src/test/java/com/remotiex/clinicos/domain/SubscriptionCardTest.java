package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.ClinicSubscriptionTestSamples.*;
import static com.remotiex.clinicos.domain.SubscriptionCardTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SubscriptionCardTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(SubscriptionCard.class);
        SubscriptionCard subscriptionCard1 = getSubscriptionCardSample1();
        SubscriptionCard subscriptionCard2 = new SubscriptionCard();
        assertThat(subscriptionCard1).isNotEqualTo(subscriptionCard2);

        subscriptionCard2.setId(subscriptionCard1.getId());
        assertThat(subscriptionCard1).isEqualTo(subscriptionCard2);

        subscriptionCard2 = getSubscriptionCardSample2();
        assertThat(subscriptionCard1).isNotEqualTo(subscriptionCard2);
    }

    @Test
    void subscriptionTest() {
        SubscriptionCard subscriptionCard = getSubscriptionCardRandomSampleGenerator();
        ClinicSubscription clinicSubscriptionBack = getClinicSubscriptionRandomSampleGenerator();

        subscriptionCard.setSubscription(clinicSubscriptionBack);
        assertThat(subscriptionCard.getSubscription()).isEqualTo(clinicSubscriptionBack);

        subscriptionCard.subscription(null);
        assertThat(subscriptionCard.getSubscription()).isNull();
    }
}
