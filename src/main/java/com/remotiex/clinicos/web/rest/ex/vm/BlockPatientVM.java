package com.remotiex.clinicos.web.rest.ex.vm;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** FR-39: why a phone number is blocked in this clinic. */
public class BlockPatientVM {

    @NotBlank
    @Size(max = 255)
    private String reason;

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
