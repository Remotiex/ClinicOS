package com.remotiex.clinicos.service.ex.dto;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * What the PATIENT sees at the unguessable receipt link. No auth. Deliberately exposes the official
 * price → discount → paid breakdown (FR-57), which is what makes verbal inflation at the desk visible.
 */
public record PublicReceiptDtoEx(
    Long receiptNo,
    Integer version,
    String clinicName,
    BigDecimal amount,
    String linesJson,
    Instant deliveredAt,
    boolean superseded
) {}
