package com.remotiex.clinicos.web.rest.ex.vm;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** Owner resolves a complaint: ADJUST the payment (reversal + corrected receipt) or DISMISS it. */
public class ResolveComplaintVM {

    public enum Action {
        ADJUST,
        DISMISS,
    }

    @NotNull
    private Action action;

    /** Required for ADJUST — the amount the payment should actually have been. */
    @DecimalMin("0.0")
    private BigDecimal adjustedAmount;

    @NotBlank
    @Size(max = 255)
    private String reason;

    public Action getAction() {
        return action;
    }

    public void setAction(Action action) {
        this.action = action;
    }

    public BigDecimal getAdjustedAmount() {
        return adjustedAmount;
    }

    public void setAdjustedAmount(BigDecimal adjustedAmount) {
        this.adjustedAmount = adjustedAmount;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
