package com.remotiex.clinicos.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class CompensationAgreementDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(CompensationAgreementDTO.class);
        CompensationAgreementDTO compensationAgreementDTO1 = new CompensationAgreementDTO();
        compensationAgreementDTO1.setId(1L);
        CompensationAgreementDTO compensationAgreementDTO2 = new CompensationAgreementDTO();
        assertThat(compensationAgreementDTO1).isNotEqualTo(compensationAgreementDTO2);
        compensationAgreementDTO2.setId(compensationAgreementDTO1.getId());
        assertThat(compensationAgreementDTO1).isEqualTo(compensationAgreementDTO2);
        compensationAgreementDTO2.setId(2L);
        assertThat(compensationAgreementDTO1).isNotEqualTo(compensationAgreementDTO2);
        compensationAgreementDTO1.setId(null);
        assertThat(compensationAgreementDTO1).isNotEqualTo(compensationAgreementDTO2);
    }
}
