package com.remotiex.clinicos.service.mapper;

import static com.remotiex.clinicos.domain.ClinicMemberAsserts.*;
import static com.remotiex.clinicos.domain.ClinicMemberTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ClinicMemberMapperTest {

    private ClinicMemberMapper clinicMemberMapper;

    @BeforeEach
    void setUp() {
        clinicMemberMapper = new ClinicMemberMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getClinicMemberSample1();
        var actual = clinicMemberMapper.toEntity(clinicMemberMapper.toDto(expected));
        assertClinicMemberAllPropertiesEquals(expected, actual);
    }
}
