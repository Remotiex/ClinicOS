package com.remotiex.clinicos.service.mapper;

import static com.remotiex.clinicos.domain.ShiftTemplateAsserts.*;
import static com.remotiex.clinicos.domain.ShiftTemplateTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ShiftTemplateMapperTest {

    private ShiftTemplateMapper shiftTemplateMapper;

    @BeforeEach
    void setUp() {
        shiftTemplateMapper = new ShiftTemplateMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getShiftTemplateSample1();
        var actual = shiftTemplateMapper.toEntity(shiftTemplateMapper.toDto(expected));
        assertShiftTemplateAllPropertiesEquals(expected, actual);
    }
}
