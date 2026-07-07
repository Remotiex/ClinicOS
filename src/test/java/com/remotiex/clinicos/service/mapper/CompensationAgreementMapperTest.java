package com.remotiex.clinicos.service.mapper;

import static com.remotiex.clinicos.domain.CompensationAgreementAsserts.*;
import static com.remotiex.clinicos.domain.CompensationAgreementTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CompensationAgreementMapperTest {

    private CompensationAgreementMapper compensationAgreementMapper;

    @BeforeEach
    void setUp() {
        compensationAgreementMapper = new CompensationAgreementMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getCompensationAgreementSample1();
        var actual = compensationAgreementMapper.toEntity(compensationAgreementMapper.toDto(expected));
        assertCompensationAgreementAllPropertiesEquals(expected, actual);
    }
}
