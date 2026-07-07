package com.remotiex.clinicos.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class BookingEventDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(BookingEventDTO.class);
        BookingEventDTO bookingEventDTO1 = new BookingEventDTO();
        bookingEventDTO1.setId(1L);
        BookingEventDTO bookingEventDTO2 = new BookingEventDTO();
        assertThat(bookingEventDTO1).isNotEqualTo(bookingEventDTO2);
        bookingEventDTO2.setId(bookingEventDTO1.getId());
        assertThat(bookingEventDTO1).isEqualTo(bookingEventDTO2);
        bookingEventDTO2.setId(2L);
        assertThat(bookingEventDTO1).isNotEqualTo(bookingEventDTO2);
        bookingEventDTO1.setId(null);
        assertThat(bookingEventDTO1).isNotEqualTo(bookingEventDTO2);
    }
}
