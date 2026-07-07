package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.ClinicTestSamples.*;
import static com.remotiex.clinicos.domain.PatientAccountTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class PatientAccountTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(PatientAccount.class);
        PatientAccount patientAccount1 = getPatientAccountSample1();
        PatientAccount patientAccount2 = new PatientAccount();
        assertThat(patientAccount1).isNotEqualTo(patientAccount2);

        patientAccount2.setId(patientAccount1.getId());
        assertThat(patientAccount1).isEqualTo(patientAccount2);

        patientAccount2 = getPatientAccountSample2();
        assertThat(patientAccount1).isNotEqualTo(patientAccount2);
    }

    @Test
    void clinicTest() {
        PatientAccount patientAccount = getPatientAccountRandomSampleGenerator();
        Clinic clinicBack = getClinicRandomSampleGenerator();

        patientAccount.setClinic(clinicBack);
        assertThat(patientAccount.getClinic()).isEqualTo(clinicBack);

        patientAccount.clinic(null);
        assertThat(patientAccount.getClinic()).isNull();
    }
}
