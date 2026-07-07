package com.remotiex.clinicos.service.mapper;

import static com.remotiex.clinicos.domain.LedgerEntryAsserts.*;
import static com.remotiex.clinicos.domain.LedgerEntryTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LedgerEntryMapperTest {

    private LedgerEntryMapper ledgerEntryMapper;

    @BeforeEach
    void setUp() {
        ledgerEntryMapper = new LedgerEntryMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getLedgerEntrySample1();
        var actual = ledgerEntryMapper.toEntity(ledgerEntryMapper.toDto(expected));
        assertLedgerEntryAllPropertiesEquals(expected, actual);
    }
}
