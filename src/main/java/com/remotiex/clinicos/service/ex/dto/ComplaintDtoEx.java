package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.ComplaintStatus;
import java.math.BigDecimal;

/** A patient's "the amount is wrong" report. Owner-only visibility (FR-58). */
public record ComplaintDtoEx(
    Long id,
    Long receiptId,
    Long receiptNo,
    BigDecimal recordedAmount,
    BigDecimal claimedAmount,
    String note,
    ComplaintStatus status,
    Long resolutionTransactionId
) {}
