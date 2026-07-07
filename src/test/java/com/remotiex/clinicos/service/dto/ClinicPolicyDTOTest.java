package com.remotiex.clinicos.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ClinicPolicyDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(ClinicPolicyDTO.class);
        ClinicPolicyDTO clinicPolicyDTO1 = new ClinicPolicyDTO();
        clinicPolicyDTO1.setId(1L);
        ClinicPolicyDTO clinicPolicyDTO2 = new ClinicPolicyDTO();
        assertThat(clinicPolicyDTO1).isNotEqualTo(clinicPolicyDTO2);
        clinicPolicyDTO2.setId(clinicPolicyDTO1.getId());
        assertThat(clinicPolicyDTO1).isEqualTo(clinicPolicyDTO2);
        clinicPolicyDTO2.setId(2L);
        assertThat(clinicPolicyDTO1).isNotEqualTo(clinicPolicyDTO2);
        clinicPolicyDTO1.setId(null);
        assertThat(clinicPolicyDTO1).isNotEqualTo(clinicPolicyDTO2);
    }
}
