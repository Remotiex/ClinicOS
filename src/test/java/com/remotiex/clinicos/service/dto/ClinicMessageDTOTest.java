package com.remotiex.clinicos.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ClinicMessageDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(ClinicMessageDTO.class);
        ClinicMessageDTO clinicMessageDTO1 = new ClinicMessageDTO();
        clinicMessageDTO1.setId(1L);
        ClinicMessageDTO clinicMessageDTO2 = new ClinicMessageDTO();
        assertThat(clinicMessageDTO1).isNotEqualTo(clinicMessageDTO2);
        clinicMessageDTO2.setId(clinicMessageDTO1.getId());
        assertThat(clinicMessageDTO1).isEqualTo(clinicMessageDTO2);
        clinicMessageDTO2.setId(2L);
        assertThat(clinicMessageDTO1).isNotEqualTo(clinicMessageDTO2);
        clinicMessageDTO1.setId(null);
        assertThat(clinicMessageDTO1).isNotEqualTo(clinicMessageDTO2);
    }
}
