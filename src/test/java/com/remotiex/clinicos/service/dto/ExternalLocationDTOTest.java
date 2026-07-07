package com.remotiex.clinicos.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ExternalLocationDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(ExternalLocationDTO.class);
        ExternalLocationDTO externalLocationDTO1 = new ExternalLocationDTO();
        externalLocationDTO1.setId(1L);
        ExternalLocationDTO externalLocationDTO2 = new ExternalLocationDTO();
        assertThat(externalLocationDTO1).isNotEqualTo(externalLocationDTO2);
        externalLocationDTO2.setId(externalLocationDTO1.getId());
        assertThat(externalLocationDTO1).isEqualTo(externalLocationDTO2);
        externalLocationDTO2.setId(2L);
        assertThat(externalLocationDTO1).isNotEqualTo(externalLocationDTO2);
        externalLocationDTO1.setId(null);
        assertThat(externalLocationDTO1).isNotEqualTo(externalLocationDTO2);
    }
}
