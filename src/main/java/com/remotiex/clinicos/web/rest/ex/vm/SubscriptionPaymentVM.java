package com.remotiex.clinicos.web.rest.ex.vm;

import com.remotiex.clinicos.domain.enumeration.SubscriptionPaymentMethod;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** {@code amount} must be the invoice's total: typing it catches a payment recorded on the wrong invoice. */
public record SubscriptionPaymentVM(
    @NotNull SubscriptionPaymentMethod method,
    @NotNull BigDecimal amount,
    @Size(max = 100) String reference
) {}
