package com.remotiex.clinicos.service.mapper;

import static com.remotiex.clinicos.domain.ClinicMessageAsserts.*;
import static com.remotiex.clinicos.domain.ClinicMessageTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ClinicMessageMapperTest {

    private ClinicMessageMapper clinicMessageMapper;

    @BeforeEach
    void setUp() {
        clinicMessageMapper = new ClinicMessageMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getClinicMessageSample1();
        var actual = clinicMessageMapper.toEntity(clinicMessageMapper.toDto(expected));
        assertClinicMessageAllPropertiesEquals(expected, actual);
    }
}
