package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.ClinicMemberTestSamples.*;
import static com.remotiex.clinicos.domain.ClinicTestSamples.*;
import static com.remotiex.clinicos.domain.ShiftTemplateTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ShiftTemplateTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ShiftTemplate.class);
        ShiftTemplate shiftTemplate1 = getShiftTemplateSample1();
        ShiftTemplate shiftTemplate2 = new ShiftTemplate();
        assertThat(shiftTemplate1).isNotEqualTo(shiftTemplate2);

        shiftTemplate2.setId(shiftTemplate1.getId());
        assertThat(shiftTemplate1).isEqualTo(shiftTemplate2);

        shiftTemplate2 = getShiftTemplateSample2();
        assertThat(shiftTemplate1).isNotEqualTo(shiftTemplate2);
    }

    @Test
    void clinicTest() {
        ShiftTemplate shiftTemplate = getShiftTemplateRandomSampleGenerator();
        Clinic clinicBack = getClinicRandomSampleGenerator();

        shiftTemplate.setClinic(clinicBack);
        assertThat(shiftTemplate.getClinic()).isEqualTo(clinicBack);

        shiftTemplate.clinic(null);
        assertThat(shiftTemplate.getClinic()).isNull();
    }

    @Test
    void doctorMemberTest() {
        ShiftTemplate shiftTemplate = getShiftTemplateRandomSampleGenerator();
        ClinicMember clinicMemberBack = getClinicMemberRandomSampleGenerator();

        shiftTemplate.setDoctorMember(clinicMemberBack);
        assertThat(shiftTemplate.getDoctorMember()).isEqualTo(clinicMemberBack);

        shiftTemplate.doctorMember(null);
        assertThat(shiftTemplate.getDoctorMember()).isNull();
    }
}
