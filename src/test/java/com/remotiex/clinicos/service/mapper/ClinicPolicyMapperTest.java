package com.remotiex.clinicos.service.mapper;

import static com.remotiex.clinicos.domain.ClinicPolicyAsserts.*;
import static com.remotiex.clinicos.domain.ClinicPolicyTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ClinicPolicyMapperTest {

    private ClinicPolicyMapper clinicPolicyMapper;

    @BeforeEach
    void setUp() {
        clinicPolicyMapper = new ClinicPolicyMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getClinicPolicySample1();
        var actual = clinicPolicyMapper.toEntity(clinicPolicyMapper.toDto(expected));
        assertClinicPolicyAllPropertiesEquals(expected, actual);
    }
}
