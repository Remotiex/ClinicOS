package com.remotiex.clinicos.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class BookingLineDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(BookingLineDTO.class);
        BookingLineDTO bookingLineDTO1 = new BookingLineDTO();
        bookingLineDTO1.setId(1L);
        BookingLineDTO bookingLineDTO2 = new BookingLineDTO();
        assertThat(bookingLineDTO1).isNotEqualTo(bookingLineDTO2);
        bookingLineDTO2.setId(bookingLineDTO1.getId());
        assertThat(bookingLineDTO1).isEqualTo(bookingLineDTO2);
        bookingLineDTO2.setId(2L);
        assertThat(bookingLineDTO1).isNotEqualTo(bookingLineDTO2);
        bookingLineDTO1.setId(null);
        assertThat(bookingLineDTO1).isNotEqualTo(bookingLineDTO2);
    }
}
