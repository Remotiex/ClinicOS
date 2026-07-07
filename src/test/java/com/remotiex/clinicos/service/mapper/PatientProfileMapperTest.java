package com.remotiex.clinicos.service.mapper;

import static com.remotiex.clinicos.domain.PatientProfileAsserts.*;
import static com.remotiex.clinicos.domain.PatientProfileTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PatientProfileMapperTest {

    private PatientProfileMapper patientProfileMapper;

    @BeforeEach
    void setUp() {
        patientProfileMapper = new PatientProfileMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getPatientProfileSample1();
        var actual = patientProfileMapper.toEntity(patientProfileMapper.toDto(expected));
        assertPatientProfileAllPropertiesEquals(expected, actual);
    }
}
