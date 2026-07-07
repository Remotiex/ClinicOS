package com.remotiex.clinicos.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ShiftTemplateDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(ShiftTemplateDTO.class);
        ShiftTemplateDTO shiftTemplateDTO1 = new ShiftTemplateDTO();
        shiftTemplateDTO1.setId(1L);
        ShiftTemplateDTO shiftTemplateDTO2 = new ShiftTemplateDTO();
        assertThat(shiftTemplateDTO1).isNotEqualTo(shiftTemplateDTO2);
        shiftTemplateDTO2.setId(shiftTemplateDTO1.getId());
        assertThat(shiftTemplateDTO1).isEqualTo(shiftTemplateDTO2);
        shiftTemplateDTO2.setId(2L);
        assertThat(shiftTemplateDTO1).isNotEqualTo(shiftTemplateDTO2);
        shiftTemplateDTO1.setId(null);
        assertThat(shiftTemplateDTO1).isNotEqualTo(shiftTemplateDTO2);
    }
}
