package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.MessageStatus;
import com.remotiex.clinicos.domain.enumeration.PaymentMethod;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * A recorded payment, with the receipt the system emitted for it (FR-56 — always, never optional).
 *
 * @param receiptStatus where the receipt's message is: QUEUED means the patient has not been sent it yet
 */
public record PaymentDtoEx(
    Long paymentId,
    Long bookingId,
    PaymentMethod method,
    BigDecimal amount,
    Long transactionId,
    Long receiptId,
    Long receiptNo,
    Integer receiptVersion,
    MessageStatus receiptStatus,
    UUID clientId
) {}
