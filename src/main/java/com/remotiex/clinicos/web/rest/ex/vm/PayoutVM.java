package com.remotiex.clinicos.web.rest.ex.vm;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** The owner hands the doctor their money: DOCTOR_PAYABLE +amount | CLINIC_CASH or CLINIC_BANK -amount. */
public class PayoutVM {

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal amount;

    /** True for cash taken from the drawer, so the day close expects less in it. False for a transfer or other money. */
    @NotNull
    private Boolean fromDrawer;

    @Size(max = 255)
    private String note;

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Boolean getFromDrawer() {
        return fromDrawer;
    }

    public void setFromDrawer(Boolean fromDrawer) {
        this.fromDrawer = fromDrawer;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
