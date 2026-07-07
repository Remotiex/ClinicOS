package com.remotiex.clinicos.service.mapper;

import static com.remotiex.clinicos.domain.PatientAccountAsserts.*;
import static com.remotiex.clinicos.domain.PatientAccountTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PatientAccountMapperTest {

    private PatientAccountMapper patientAccountMapper;

    @BeforeEach
    void setUp() {
        patientAccountMapper = new PatientAccountMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getPatientAccountSample1();
        var actual = patientAccountMapper.toEntity(patientAccountMapper.toDto(expected));
        assertPatientAccountAllPropertiesEquals(expected, actual);
    }
}
