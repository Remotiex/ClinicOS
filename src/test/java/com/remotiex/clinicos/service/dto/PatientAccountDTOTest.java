package com.remotiex.clinicos.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class PatientAccountDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(PatientAccountDTO.class);
        PatientAccountDTO patientAccountDTO1 = new PatientAccountDTO();
        patientAccountDTO1.setId(1L);
        PatientAccountDTO patientAccountDTO2 = new PatientAccountDTO();
        assertThat(patientAccountDTO1).isNotEqualTo(patientAccountDTO2);
        patientAccountDTO2.setId(patientAccountDTO1.getId());
        assertThat(patientAccountDTO1).isEqualTo(patientAccountDTO2);
        patientAccountDTO2.setId(2L);
        assertThat(patientAccountDTO1).isNotEqualTo(patientAccountDTO2);
        patientAccountDTO1.setId(null);
        assertThat(patientAccountDTO1).isNotEqualTo(patientAccountDTO2);
    }
}
