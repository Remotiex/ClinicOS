package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.PaymobPurpose;
import com.remotiex.clinicos.domain.enumeration.PaymobStatus;
import java.time.Instant;

/**
 * The owner's latest visit to Paymob or charge of their card, so the app can wait for its result.
 *
 * @param invoiceId empty when a card was being saved
 * @param cardSaved Paymob reports a payment and a card separately, so the card can come a moment later
 */
public record PaymobAttemptDtoEx(
    Long id,
    PaymobPurpose purpose,
    PaymobStatus status,
    Long invoiceId,
    Instant startedAt,
    boolean cardSaved
) {}
