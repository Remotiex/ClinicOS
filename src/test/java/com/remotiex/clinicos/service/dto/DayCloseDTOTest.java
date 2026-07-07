package com.remotiex.clinicos.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class DayCloseDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(DayCloseDTO.class);
        DayCloseDTO dayCloseDTO1 = new DayCloseDTO();
        dayCloseDTO1.setId(1L);
        DayCloseDTO dayCloseDTO2 = new DayCloseDTO();
        assertThat(dayCloseDTO1).isNotEqualTo(dayCloseDTO2);
        dayCloseDTO2.setId(dayCloseDTO1.getId());
        assertThat(dayCloseDTO1).isEqualTo(dayCloseDTO2);
        dayCloseDTO2.setId(2L);
        assertThat(dayCloseDTO1).isNotEqualTo(dayCloseDTO2);
        dayCloseDTO1.setId(null);
        assertThat(dayCloseDTO1).isNotEqualTo(dayCloseDTO2);
    }
}
