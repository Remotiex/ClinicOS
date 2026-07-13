package com.remotiex.clinicos.web.rest.ex.vm;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** FR-58: the patient taps "لو المبلغ غير صحيح اضغط هنا" on their receipt. Routes to the OWNER only. */
public class OpenComplaintVM {

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal claimedAmount;

    @Size(max = 500)
    private String note;

    public BigDecimal getClaimedAmount() {
        return claimedAmount;
    }

    public void setClaimedAmount(BigDecimal claimedAmount) {
        this.claimedAmount = claimedAmount;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
