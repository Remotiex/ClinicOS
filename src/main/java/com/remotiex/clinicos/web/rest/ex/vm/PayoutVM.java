package com.remotiex.clinicos.web.rest.ex.vm;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** The owner hands the doctor their money: DOCTOR_PAYABLE +amount | CLINIC_CASH -amount. */
public class PayoutVM {

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal amount;

    @Size(max = 255)
    private String note;

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
