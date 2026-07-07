package com.remotiex.clinicos.service.mapper;

import static com.remotiex.clinicos.domain.SubstitutionOfferAsserts.*;
import static com.remotiex.clinicos.domain.SubstitutionOfferTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SubstitutionOfferMapperTest {

    private SubstitutionOfferMapper substitutionOfferMapper;

    @BeforeEach
    void setUp() {
        substitutionOfferMapper = new SubstitutionOfferMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getSubstitutionOfferSample1();
        var actual = substitutionOfferMapper.toEntity(substitutionOfferMapper.toDto(expected));
        assertSubstitutionOfferAllPropertiesEquals(expected, actual);
    }
}
