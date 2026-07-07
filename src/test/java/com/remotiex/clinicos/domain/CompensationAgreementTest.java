package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.ClinicMemberTestSamples.*;
import static com.remotiex.clinicos.domain.ClinicTestSamples.*;
import static com.remotiex.clinicos.domain.CompensationAgreementTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class CompensationAgreementTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(CompensationAgreement.class);
        CompensationAgreement compensationAgreement1 = getCompensationAgreementSample1();
        CompensationAgreement compensationAgreement2 = new CompensationAgreement();
        assertThat(compensationAgreement1).isNotEqualTo(compensationAgreement2);

        compensationAgreement2.setId(compensationAgreement1.getId());
        assertThat(compensationAgreement1).isEqualTo(compensationAgreement2);

        compensationAgreement2 = getCompensationAgreementSample2();
        assertThat(compensationAgreement1).isNotEqualTo(compensationAgreement2);
    }

    @Test
    void clinicTest() {
        CompensationAgreement compensationAgreement = getCompensationAgreementRandomSampleGenerator();
        Clinic clinicBack = getClinicRandomSampleGenerator();

        compensationAgreement.setClinic(clinicBack);
        assertThat(compensationAgreement.getClinic()).isEqualTo(clinicBack);

        compensationAgreement.clinic(null);
        assertThat(compensationAgreement.getClinic()).isNull();
    }

    @Test
    void doctorMemberTest() {
        CompensationAgreement compensationAgreement = getCompensationAgreementRandomSampleGenerator();
        ClinicMember clinicMemberBack = getClinicMemberRandomSampleGenerator();

        compensationAgreement.setDoctorMember(clinicMemberBack);
        assertThat(compensationAgreement.getDoctorMember()).isEqualTo(clinicMemberBack);

        compensationAgreement.doctorMember(null);
        assertThat(compensationAgreement.getDoctorMember()).isNull();
    }
}
