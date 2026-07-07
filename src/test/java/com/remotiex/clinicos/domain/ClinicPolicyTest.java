package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.ClinicPolicyTestSamples.*;
import static com.remotiex.clinicos.domain.ClinicTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ClinicPolicyTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ClinicPolicy.class);
        ClinicPolicy clinicPolicy1 = getClinicPolicySample1();
        ClinicPolicy clinicPolicy2 = new ClinicPolicy();
        assertThat(clinicPolicy1).isNotEqualTo(clinicPolicy2);

        clinicPolicy2.setId(clinicPolicy1.getId());
        assertThat(clinicPolicy1).isEqualTo(clinicPolicy2);

        clinicPolicy2 = getClinicPolicySample2();
        assertThat(clinicPolicy1).isNotEqualTo(clinicPolicy2);
    }

    @Test
    void clinicTest() {
        ClinicPolicy clinicPolicy = getClinicPolicyRandomSampleGenerator();
        Clinic clinicBack = getClinicRandomSampleGenerator();

        clinicPolicy.setClinic(clinicBack);
        assertThat(clinicPolicy.getClinic()).isEqualTo(clinicBack);

        clinicPolicy.clinic(null);
        assertThat(clinicPolicy.getClinic()).isNull();
    }
}
