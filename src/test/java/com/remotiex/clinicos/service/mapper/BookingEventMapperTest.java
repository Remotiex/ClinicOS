package com.remotiex.clinicos.service.mapper;

import static com.remotiex.clinicos.domain.BookingEventAsserts.*;
import static com.remotiex.clinicos.domain.BookingEventTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BookingEventMapperTest {

    private BookingEventMapper bookingEventMapper;

    @BeforeEach
    void setUp() {
        bookingEventMapper = new BookingEventMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getBookingEventSample1();
        var actual = bookingEventMapper.toEntity(bookingEventMapper.toDto(expected));
        assertBookingEventAllPropertiesEquals(expected, actual);
    }
}
