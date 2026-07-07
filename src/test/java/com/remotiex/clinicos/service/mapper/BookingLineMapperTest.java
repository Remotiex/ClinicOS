package com.remotiex.clinicos.service.mapper;

import static com.remotiex.clinicos.domain.BookingLineAsserts.*;
import static com.remotiex.clinicos.domain.BookingLineTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BookingLineMapperTest {

    private BookingLineMapper bookingLineMapper;

    @BeforeEach
    void setUp() {
        bookingLineMapper = new BookingLineMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getBookingLineSample1();
        var actual = bookingLineMapper.toEntity(bookingLineMapper.toDto(expected));
        assertBookingLineAllPropertiesEquals(expected, actual);
    }
}
