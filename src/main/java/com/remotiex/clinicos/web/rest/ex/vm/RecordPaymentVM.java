package com.remotiex.clinicos.web.rest.ex.vm;

import com.remotiex.clinicos.domain.enumeration.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Record a payment (FR-17). Recording it POSTS the ledger and SYSTEM-SENDS a receipt — the receptionist
 * has no say in whether the receipt goes out. That is the anti-fraud control.
 */
public class RecordPaymentVM {

    @NotNull
    private PaymentMethod method;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal amount;

    /** Transfer proof for Instapay/wallet. */
    @Size(max = 512)
    private String screenshotUrl;

    private UUID clientId;

    public PaymentMethod getMethod() {
        return method;
    }

    public void setMethod(PaymentMethod method) {
        this.method = method;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getScreenshotUrl() {
        return screenshotUrl;
    }

    public void setScreenshotUrl(String screenshotUrl) {
        this.screenshotUrl = screenshotUrl;
    }

    public UUID getClientId() {
        return clientId;
    }

    public void setClientId(UUID clientId) {
        this.clientId = clientId;
    }
}
