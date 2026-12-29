package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.ServiceKind;
import java.math.BigDecimal;

/** One billed line. {@code net = priceAtTime - discount} — this is what the patient pays for it. */
public record BookingLineDtoEx(
    Long id,
    Long serviceItemId,
    String serviceName,
    ServiceKind kind,
    BigDecimal priceAtTime,
    BigDecimal discount,
    String discountReason,
    BigDecimal net,
    /** The price-list price, when another one was charged. Null otherwise. */
    BigDecimal listPrice,
    String priceReason
) {}
