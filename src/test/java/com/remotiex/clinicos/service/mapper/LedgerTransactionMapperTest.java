package com.remotiex.clinicos.service.mapper;

import static com.remotiex.clinicos.domain.LedgerTransactionAsserts.*;
import static com.remotiex.clinicos.domain.LedgerTransactionTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LedgerTransactionMapperTest {

    private LedgerTransactionMapper ledgerTransactionMapper;

    @BeforeEach
    void setUp() {
        ledgerTransactionMapper = new LedgerTransactionMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getLedgerTransactionSample1();
        var actual = ledgerTransactionMapper.toEntity(ledgerTransactionMapper.toDto(expected));
        assertLedgerTransactionAllPropertiesEquals(expected, actual);
    }
}
