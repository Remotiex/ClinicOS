package com.remotiex.clinicos.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SubstitutionOfferDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(SubstitutionOfferDTO.class);
        SubstitutionOfferDTO substitutionOfferDTO1 = new SubstitutionOfferDTO();
        substitutionOfferDTO1.setId(1L);
        SubstitutionOfferDTO substitutionOfferDTO2 = new SubstitutionOfferDTO();
        assertThat(substitutionOfferDTO1).isNotEqualTo(substitutionOfferDTO2);
        substitutionOfferDTO2.setId(substitutionOfferDTO1.getId());
        assertThat(substitutionOfferDTO1).isEqualTo(substitutionOfferDTO2);
        substitutionOfferDTO2.setId(2L);
        assertThat(substitutionOfferDTO1).isNotEqualTo(substitutionOfferDTO2);
        substitutionOfferDTO1.setId(null);
        assertThat(substitutionOfferDTO1).isNotEqualTo(substitutionOfferDTO2);
    }
}
