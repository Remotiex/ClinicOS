package com.remotiex.clinicos.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class WaitlistEntryDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(WaitlistEntryDTO.class);
        WaitlistEntryDTO waitlistEntryDTO1 = new WaitlistEntryDTO();
        waitlistEntryDTO1.setId(1L);
        WaitlistEntryDTO waitlistEntryDTO2 = new WaitlistEntryDTO();
        assertThat(waitlistEntryDTO1).isNotEqualTo(waitlistEntryDTO2);
        waitlistEntryDTO2.setId(waitlistEntryDTO1.getId());
        assertThat(waitlistEntryDTO1).isEqualTo(waitlistEntryDTO2);
        waitlistEntryDTO2.setId(2L);
        assertThat(waitlistEntryDTO1).isNotEqualTo(waitlistEntryDTO2);
        waitlistEntryDTO1.setId(null);
        assertThat(waitlistEntryDTO1).isNotEqualTo(waitlistEntryDTO2);
    }
}
