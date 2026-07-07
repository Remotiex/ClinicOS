package com.remotiex.clinicos.service.mapper;

import static com.remotiex.clinicos.domain.WaitlistEntryAsserts.*;
import static com.remotiex.clinicos.domain.WaitlistEntryTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WaitlistEntryMapperTest {

    private WaitlistEntryMapper waitlistEntryMapper;

    @BeforeEach
    void setUp() {
        waitlistEntryMapper = new WaitlistEntryMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getWaitlistEntrySample1();
        var actual = waitlistEntryMapper.toEntity(waitlistEntryMapper.toDto(expected));
        assertWaitlistEntryAllPropertiesEquals(expected, actual);
    }
}
