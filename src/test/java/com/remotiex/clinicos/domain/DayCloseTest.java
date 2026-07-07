package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.ClinicTestSamples.*;
import static com.remotiex.clinicos.domain.DayCloseTestSamples.*;
import static com.remotiex.clinicos.domain.UserProfileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class DayCloseTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(DayClose.class);
        DayClose dayClose1 = getDayCloseSample1();
        DayClose dayClose2 = new DayClose();
        assertThat(dayClose1).isNotEqualTo(dayClose2);

        dayClose2.setId(dayClose1.getId());
        assertThat(dayClose1).isEqualTo(dayClose2);

        dayClose2 = getDayCloseSample2();
        assertThat(dayClose1).isNotEqualTo(dayClose2);
    }

    @Test
    void clinicTest() {
        DayClose dayClose = getDayCloseRandomSampleGenerator();
        Clinic clinicBack = getClinicRandomSampleGenerator();

        dayClose.setClinic(clinicBack);
        assertThat(dayClose.getClinic()).isEqualTo(clinicBack);

        dayClose.clinic(null);
        assertThat(dayClose.getClinic()).isNull();
    }

    @Test
    void closedByTest() {
        DayClose dayClose = getDayCloseRandomSampleGenerator();
        UserProfile userProfileBack = getUserProfileRandomSampleGenerator();

        dayClose.setClosedBy(userProfileBack);
        assertThat(dayClose.getClosedBy()).isEqualTo(userProfileBack);

        dayClose.closedBy(null);
        assertThat(dayClose.getClosedBy()).isNull();
    }
}
