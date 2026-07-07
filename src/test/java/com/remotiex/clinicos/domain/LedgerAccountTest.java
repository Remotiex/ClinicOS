package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.ClinicMemberTestSamples.*;
import static com.remotiex.clinicos.domain.ClinicTestSamples.*;
import static com.remotiex.clinicos.domain.LedgerAccountTestSamples.*;
import static com.remotiex.clinicos.domain.PatientAccountTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class LedgerAccountTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(LedgerAccount.class);
        LedgerAccount ledgerAccount1 = getLedgerAccountSample1();
        LedgerAccount ledgerAccount2 = new LedgerAccount();
        assertThat(ledgerAccount1).isNotEqualTo(ledgerAccount2);

        ledgerAccount2.setId(ledgerAccount1.getId());
        assertThat(ledgerAccount1).isEqualTo(ledgerAccount2);

        ledgerAccount2 = getLedgerAccountSample2();
        assertThat(ledgerAccount1).isNotEqualTo(ledgerAccount2);
    }

    @Test
    void clinicTest() {
        LedgerAccount ledgerAccount = getLedgerAccountRandomSampleGenerator();
        Clinic clinicBack = getClinicRandomSampleGenerator();

        ledgerAccount.setClinic(clinicBack);
        assertThat(ledgerAccount.getClinic()).isEqualTo(clinicBack);

        ledgerAccount.clinic(null);
        assertThat(ledgerAccount.getClinic()).isNull();
    }

    @Test
    void doctorMemberTest() {
        LedgerAccount ledgerAccount = getLedgerAccountRandomSampleGenerator();
        ClinicMember clinicMemberBack = getClinicMemberRandomSampleGenerator();

        ledgerAccount.setDoctorMember(clinicMemberBack);
        assertThat(ledgerAccount.getDoctorMember()).isEqualTo(clinicMemberBack);

        ledgerAccount.doctorMember(null);
        assertThat(ledgerAccount.getDoctorMember()).isNull();
    }

    @Test
    void patientAccountTest() {
        LedgerAccount ledgerAccount = getLedgerAccountRandomSampleGenerator();
        PatientAccount patientAccountBack = getPatientAccountRandomSampleGenerator();

        ledgerAccount.setPatientAccount(patientAccountBack);
        assertThat(ledgerAccount.getPatientAccount()).isEqualTo(patientAccountBack);

        ledgerAccount.patientAccount(null);
        assertThat(ledgerAccount.getPatientAccount()).isNull();
    }
}
