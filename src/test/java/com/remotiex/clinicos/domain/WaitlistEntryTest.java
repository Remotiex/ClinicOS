package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.ClinicTestSamples.*;
import static com.remotiex.clinicos.domain.PatientProfileTestSamples.*;
import static com.remotiex.clinicos.domain.ShiftInstanceTestSamples.*;
import static com.remotiex.clinicos.domain.WaitlistEntryTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class WaitlistEntryTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(WaitlistEntry.class);
        WaitlistEntry waitlistEntry1 = getWaitlistEntrySample1();
        WaitlistEntry waitlistEntry2 = new WaitlistEntry();
        assertThat(waitlistEntry1).isNotEqualTo(waitlistEntry2);

        waitlistEntry2.setId(waitlistEntry1.getId());
        assertThat(waitlistEntry1).isEqualTo(waitlistEntry2);

        waitlistEntry2 = getWaitlistEntrySample2();
        assertThat(waitlistEntry1).isNotEqualTo(waitlistEntry2);
    }

    @Test
    void clinicTest() {
        WaitlistEntry waitlistEntry = getWaitlistEntryRandomSampleGenerator();
        Clinic clinicBack = getClinicRandomSampleGenerator();

        waitlistEntry.setClinic(clinicBack);
        assertThat(waitlistEntry.getClinic()).isEqualTo(clinicBack);

        waitlistEntry.clinic(null);
        assertThat(waitlistEntry.getClinic()).isNull();
    }

    @Test
    void shiftInstanceTest() {
        WaitlistEntry waitlistEntry = getWaitlistEntryRandomSampleGenerator();
        ShiftInstance shiftInstanceBack = getShiftInstanceRandomSampleGenerator();

        waitlistEntry.setShiftInstance(shiftInstanceBack);
        assertThat(waitlistEntry.getShiftInstance()).isEqualTo(shiftInstanceBack);

        waitlistEntry.shiftInstance(null);
        assertThat(waitlistEntry.getShiftInstance()).isNull();
    }

    @Test
    void profileTest() {
        WaitlistEntry waitlistEntry = getWaitlistEntryRandomSampleGenerator();
        PatientProfile patientProfileBack = getPatientProfileRandomSampleGenerator();

        waitlistEntry.setProfile(patientProfileBack);
        assertThat(waitlistEntry.getProfile()).isEqualTo(patientProfileBack);

        waitlistEntry.profile(null);
        assertThat(waitlistEntry.getProfile()).isNull();
    }
}
