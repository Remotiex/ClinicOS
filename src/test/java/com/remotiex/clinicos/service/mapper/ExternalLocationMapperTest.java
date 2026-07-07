package com.remotiex.clinicos.service.mapper;

import static com.remotiex.clinicos.domain.ExternalLocationAsserts.*;
import static com.remotiex.clinicos.domain.ExternalLocationTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ExternalLocationMapperTest {

    private ExternalLocationMapper externalLocationMapper;

    @BeforeEach
    void setUp() {
        externalLocationMapper = new ExternalLocationMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getExternalLocationSample1();
        var actual = externalLocationMapper.toEntity(externalLocationMapper.toDto(expected));
        assertExternalLocationAllPropertiesEquals(expected, actual);
    }
}
