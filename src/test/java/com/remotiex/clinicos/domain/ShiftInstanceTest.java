package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.ClinicMemberTestSamples.*;
import static com.remotiex.clinicos.domain.ClinicTestSamples.*;
import static com.remotiex.clinicos.domain.ShiftInstanceTestSamples.*;
import static com.remotiex.clinicos.domain.ShiftTemplateTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ShiftInstanceTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ShiftInstance.class);
        ShiftInstance shiftInstance1 = getShiftInstanceSample1();
        ShiftInstance shiftInstance2 = new ShiftInstance();
        assertThat(shiftInstance1).isNotEqualTo(shiftInstance2);

        shiftInstance2.setId(shiftInstance1.getId());
        assertThat(shiftInstance1).isEqualTo(shiftInstance2);

        shiftInstance2 = getShiftInstanceSample2();
        assertThat(shiftInstance1).isNotEqualTo(shiftInstance2);
    }

    @Test
    void clinicTest() {
        ShiftInstance shiftInstance = getShiftInstanceRandomSampleGenerator();
        Clinic clinicBack = getClinicRandomSampleGenerator();

        shiftInstance.setClinic(clinicBack);
        assertThat(shiftInstance.getClinic()).isEqualTo(clinicBack);

        shiftInstance.clinic(null);
        assertThat(shiftInstance.getClinic()).isNull();
    }

    @Test
    void templateTest() {
        ShiftInstance shiftInstance = getShiftInstanceRandomSampleGenerator();
        ShiftTemplate shiftTemplateBack = getShiftTemplateRandomSampleGenerator();

        shiftInstance.setTemplate(shiftTemplateBack);
        assertThat(shiftInstance.getTemplate()).isEqualTo(shiftTemplateBack);

        shiftInstance.template(null);
        assertThat(shiftInstance.getTemplate()).isNull();
    }

    @Test
    void doctorMemberTest() {
        ShiftInstance shiftInstance = getShiftInstanceRandomSampleGenerator();
        ClinicMember clinicMemberBack = getClinicMemberRandomSampleGenerator();

        shiftInstance.setDoctorMember(clinicMemberBack);
        assertThat(shiftInstance.getDoctorMember()).isEqualTo(clinicMemberBack);

        shiftInstance.doctorMember(null);
        assertThat(shiftInstance.getDoctorMember()).isNull();
    }

    @Test
    void replacedDoctorTest() {
        ShiftInstance shiftInstance = getShiftInstanceRandomSampleGenerator();
        ClinicMember clinicMemberBack = getClinicMemberRandomSampleGenerator();

        shiftInstance.setReplacedDoctor(clinicMemberBack);
        assertThat(shiftInstance.getReplacedDoctor()).isEqualTo(clinicMemberBack);

        shiftInstance.replacedDoctor(null);
        assertThat(shiftInstance.getReplacedDoctor()).isNull();
    }
}
