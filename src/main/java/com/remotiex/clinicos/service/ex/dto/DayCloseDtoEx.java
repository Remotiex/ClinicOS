package com.remotiex.clinicos.service.ex.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** End-of-day (FR-20). {@code discrepancy = countedCash - expectedCash}; flagged to the owner. */
public record DayCloseDtoEx(
    Long id,
    LocalDate date,
    BigDecimal expectedCash,
    BigDecimal countedCash,
    BigDecimal discrepancy,
    String note,
    int shiftsClosed,
    int rentAccruals
) {}
