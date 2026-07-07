package com.remotiex.clinicos.service.mapper;

import static com.remotiex.clinicos.domain.LedgerAccountAsserts.*;
import static com.remotiex.clinicos.domain.LedgerAccountTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LedgerAccountMapperTest {

    private LedgerAccountMapper ledgerAccountMapper;

    @BeforeEach
    void setUp() {
        ledgerAccountMapper = new LedgerAccountMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getLedgerAccountSample1();
        var actual = ledgerAccountMapper.toEntity(ledgerAccountMapper.toDto(expected));
        assertLedgerAccountAllPropertiesEquals(expected, actual);
    }
}
