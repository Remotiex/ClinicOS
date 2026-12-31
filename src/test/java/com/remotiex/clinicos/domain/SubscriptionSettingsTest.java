package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.SubscriptionSettingsTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SubscriptionSettingsTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(SubscriptionSettings.class);
        SubscriptionSettings subscriptionSettings1 = getSubscriptionSettingsSample1();
        SubscriptionSettings subscriptionSettings2 = new SubscriptionSettings();
        assertThat(subscriptionSettings1).isNotEqualTo(subscriptionSettings2);

        subscriptionSettings2.setId(subscriptionSettings1.getId());
        assertThat(subscriptionSettings1).isEqualTo(subscriptionSettings2);

        subscriptionSettings2 = getSubscriptionSettingsSample2();
        assertThat(subscriptionSettings1).isNotEqualTo(subscriptionSettings2);
    }
}
