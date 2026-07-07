package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.ClinicTestSamples.*;
import static com.remotiex.clinicos.domain.PatientAccountTestSamples.*;
import static com.remotiex.clinicos.domain.PatientProfileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class PatientProfileTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(PatientProfile.class);
        PatientProfile patientProfile1 = getPatientProfileSample1();
        PatientProfile patientProfile2 = new PatientProfile();
        assertThat(patientProfile1).isNotEqualTo(patientProfile2);

        patientProfile2.setId(patientProfile1.getId());
        assertThat(patientProfile1).isEqualTo(patientProfile2);

        patientProfile2 = getPatientProfileSample2();
        assertThat(patientProfile1).isNotEqualTo(patientProfile2);
    }

    @Test
    void clinicTest() {
        PatientProfile patientProfile = getPatientProfileRandomSampleGenerator();
        Clinic clinicBack = getClinicRandomSampleGenerator();

        patientProfile.setClinic(clinicBack);
        assertThat(patientProfile.getClinic()).isEqualTo(clinicBack);

        patientProfile.clinic(null);
        assertThat(patientProfile.getClinic()).isNull();
    }

    @Test
    void accountTest() {
        PatientProfile patientProfile = getPatientProfileRandomSampleGenerator();
        PatientAccount patientAccountBack = getPatientAccountRandomSampleGenerator();

        patientProfile.setAccount(patientAccountBack);
        assertThat(patientProfile.getAccount()).isEqualTo(patientAccountBack);

        patientProfile.account(null);
        assertThat(patientProfile.getAccount()).isNull();
    }
}
