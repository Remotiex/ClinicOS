package com.remotiex.clinicos.web.rest.ex.vm;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * FR-59: edit or void a recorded payment. The original ledger posting is REVERSED and a corrected one
 * posted; a corrected receipt is re-sent to the patient. Silent edits are impossible.
 * {@code amount = 0} voids the payment.
 */
public class EditPaymentVM {

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal amount;

    @NotBlank
    @Size(max = 255)
    private String reason;

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
