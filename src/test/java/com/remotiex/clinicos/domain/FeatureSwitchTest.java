package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.FeatureSwitchTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class FeatureSwitchTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(FeatureSwitch.class);
        FeatureSwitch featureSwitch1 = getFeatureSwitchSample1();
        FeatureSwitch featureSwitch2 = new FeatureSwitch();
        assertThat(featureSwitch1).isNotEqualTo(featureSwitch2);

        featureSwitch2.setId(featureSwitch1.getId());
        assertThat(featureSwitch1).isEqualTo(featureSwitch2);

        featureSwitch2 = getFeatureSwitchSample2();
        assertThat(featureSwitch1).isNotEqualTo(featureSwitch2);
    }
}
