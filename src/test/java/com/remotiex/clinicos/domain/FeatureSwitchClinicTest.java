package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.ClinicTestSamples.*;
import static com.remotiex.clinicos.domain.FeatureSwitchClinicTestSamples.*;
import static com.remotiex.clinicos.domain.FeatureSwitchTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class FeatureSwitchClinicTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(FeatureSwitchClinic.class);
        FeatureSwitchClinic featureSwitchClinic1 = getFeatureSwitchClinicSample1();
        FeatureSwitchClinic featureSwitchClinic2 = new FeatureSwitchClinic();
        assertThat(featureSwitchClinic1).isNotEqualTo(featureSwitchClinic2);

        featureSwitchClinic2.setId(featureSwitchClinic1.getId());
        assertThat(featureSwitchClinic1).isEqualTo(featureSwitchClinic2);

        featureSwitchClinic2 = getFeatureSwitchClinicSample2();
        assertThat(featureSwitchClinic1).isNotEqualTo(featureSwitchClinic2);
    }

    @Test
    void featureSwitchTest() {
        FeatureSwitchClinic featureSwitchClinic = getFeatureSwitchClinicRandomSampleGenerator();
        FeatureSwitch featureSwitchBack = getFeatureSwitchRandomSampleGenerator();

        featureSwitchClinic.setFeatureSwitch(featureSwitchBack);
        assertThat(featureSwitchClinic.getFeatureSwitch()).isEqualTo(featureSwitchBack);

        featureSwitchClinic.featureSwitch(null);
        assertThat(featureSwitchClinic.getFeatureSwitch()).isNull();
    }

    @Test
    void clinicTest() {
        FeatureSwitchClinic featureSwitchClinic = getFeatureSwitchClinicRandomSampleGenerator();
        Clinic clinicBack = getClinicRandomSampleGenerator();

        featureSwitchClinic.setClinic(clinicBack);
        assertThat(featureSwitchClinic.getClinic()).isEqualTo(clinicBack);

        featureSwitchClinic.clinic(null);
        assertThat(featureSwitchClinic.getClinic()).isNull();
    }
}
