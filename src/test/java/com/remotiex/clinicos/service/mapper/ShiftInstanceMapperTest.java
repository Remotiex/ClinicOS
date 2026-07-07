package com.remotiex.clinicos.service.mapper;

import static com.remotiex.clinicos.domain.ShiftInstanceAsserts.*;
import static com.remotiex.clinicos.domain.ShiftInstanceTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ShiftInstanceMapperTest {

    private ShiftInstanceMapper shiftInstanceMapper;

    @BeforeEach
    void setUp() {
        shiftInstanceMapper = new ShiftInstanceMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getShiftInstanceSample1();
        var actual = shiftInstanceMapper.toEntity(shiftInstanceMapper.toDto(expected));
        assertShiftInstanceAllPropertiesEquals(expected, actual);
    }
}
