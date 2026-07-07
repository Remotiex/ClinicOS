package com.remotiex.clinicos.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ShiftInstanceDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(ShiftInstanceDTO.class);
        ShiftInstanceDTO shiftInstanceDTO1 = new ShiftInstanceDTO();
        shiftInstanceDTO1.setId(1L);
        ShiftInstanceDTO shiftInstanceDTO2 = new ShiftInstanceDTO();
        assertThat(shiftInstanceDTO1).isNotEqualTo(shiftInstanceDTO2);
        shiftInstanceDTO2.setId(shiftInstanceDTO1.getId());
        assertThat(shiftInstanceDTO1).isEqualTo(shiftInstanceDTO2);
        shiftInstanceDTO2.setId(2L);
        assertThat(shiftInstanceDTO1).isNotEqualTo(shiftInstanceDTO2);
        shiftInstanceDTO1.setId(null);
        assertThat(shiftInstanceDTO1).isNotEqualTo(shiftInstanceDTO2);
    }
}
