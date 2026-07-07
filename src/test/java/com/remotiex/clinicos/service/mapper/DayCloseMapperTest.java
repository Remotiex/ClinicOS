package com.remotiex.clinicos.service.mapper;

import static com.remotiex.clinicos.domain.DayCloseAsserts.*;
import static com.remotiex.clinicos.domain.DayCloseTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DayCloseMapperTest {

    private DayCloseMapper dayCloseMapper;

    @BeforeEach
    void setUp() {
        dayCloseMapper = new DayCloseMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getDayCloseSample1();
        var actual = dayCloseMapper.toEntity(dayCloseMapper.toDto(expected));
        assertDayCloseAllPropertiesEquals(expected, actual);
    }
}
