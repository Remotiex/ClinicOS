package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.ClinicMemberTestSamples.*;
import static com.remotiex.clinicos.domain.ClinicTestSamples.*;
import static com.remotiex.clinicos.domain.UserProfileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ClinicMemberTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ClinicMember.class);
        ClinicMember clinicMember1 = getClinicMemberSample1();
        ClinicMember clinicMember2 = new ClinicMember();
        assertThat(clinicMember1).isNotEqualTo(clinicMember2);

        clinicMember2.setId(clinicMember1.getId());
        assertThat(clinicMember1).isEqualTo(clinicMember2);

        clinicMember2 = getClinicMemberSample2();
        assertThat(clinicMember1).isNotEqualTo(clinicMember2);
    }

    @Test
    void clinicTest() {
        ClinicMember clinicMember = getClinicMemberRandomSampleGenerator();
        Clinic clinicBack = getClinicRandomSampleGenerator();

        clinicMember.setClinic(clinicBack);
        assertThat(clinicMember.getClinic()).isEqualTo(clinicBack);

        clinicMember.clinic(null);
        assertThat(clinicMember.getClinic()).isNull();
    }

    @Test
    void userProfileTest() {
        ClinicMember clinicMember = getClinicMemberRandomSampleGenerator();
        UserProfile userProfileBack = getUserProfileRandomSampleGenerator();

        clinicMember.setUserProfile(userProfileBack);
        assertThat(clinicMember.getUserProfile()).isEqualTo(userProfileBack);

        clinicMember.userProfile(null);
        assertThat(clinicMember.getUserProfile()).isNull();
    }
}
