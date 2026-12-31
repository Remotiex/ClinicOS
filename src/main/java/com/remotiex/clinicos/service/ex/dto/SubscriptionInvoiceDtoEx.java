package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.SubscriptionInvoiceKind;
import com.remotiex.clinicos.domain.enumeration.SubscriptionInvoiceStatus;
import com.remotiex.clinicos.domain.enumeration.SubscriptionPaymentMethod;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/** {@code lastDay} is the last day the invoice pays for. The payment fields are empty until it is paid. */
public record SubscriptionInvoiceDtoEx(
    Long id,
    String number,
    SubscriptionInvoiceKind kind,
    SubscriptionInvoiceStatus status,
    SubscriptionPlanDtoEx plan,
    LocalDate firstDay,
    LocalDate lastDay,
    BigDecimal netAmount,
    BigDecimal vatRate,
    BigDecimal vatAmount,
    BigDecimal totalAmount,
    Instant issuedAt,
    Instant paidAt,
    SubscriptionPaymentMethod paymentMethod,
    String paymentReference
) {}
