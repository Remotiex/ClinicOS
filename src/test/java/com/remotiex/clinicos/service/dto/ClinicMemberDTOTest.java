package com.remotiex.clinicos.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ClinicMemberDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(ClinicMemberDTO.class);
        ClinicMemberDTO clinicMemberDTO1 = new ClinicMemberDTO();
        clinicMemberDTO1.setId(1L);
        ClinicMemberDTO clinicMemberDTO2 = new ClinicMemberDTO();
        assertThat(clinicMemberDTO1).isNotEqualTo(clinicMemberDTO2);
        clinicMemberDTO2.setId(clinicMemberDTO1.getId());
        assertThat(clinicMemberDTO1).isEqualTo(clinicMemberDTO2);
        clinicMemberDTO2.setId(2L);
        assertThat(clinicMemberDTO1).isNotEqualTo(clinicMemberDTO2);
        clinicMemberDTO1.setId(null);
        assertThat(clinicMemberDTO1).isNotEqualTo(clinicMemberDTO2);
    }
}
