package com.remotiex.clinicos.service.mapper;

import static com.remotiex.clinicos.domain.ClinicAsserts.*;
import static com.remotiex.clinicos.domain.ClinicTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ClinicMapperTest {

    private ClinicMapper clinicMapper;

    @BeforeEach
    void setUp() {
        clinicMapper = new ClinicMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getClinicSample1();
        var actual = clinicMapper.toEntity(clinicMapper.toDto(expected));
        assertClinicAllPropertiesEquals(expected, actual);
    }
}
