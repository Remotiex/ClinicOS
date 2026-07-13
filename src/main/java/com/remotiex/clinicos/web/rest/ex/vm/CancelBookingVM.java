package com.remotiex.clinicos.web.rest.ex.vm;

import jakarta.validation.constraints.Size;

/**
 * Cancel a booking. {@code byPatient=true} → CANCELLED_PATIENT, otherwise CANCELLED_CLINIC.
 * The distinction matters: a clinic-side cancellation always entitles the patient to a full
 * refund/credit, so {@code reason} is recorded to tell shift-cancel / capacity-cut / substitution apart.
 */
public class CancelBookingVM {

    private boolean byPatient;

    @Size(max = 255)
    private String reason;

    public boolean isByPatient() {
        return byPatient;
    }

    public void setByPatient(boolean byPatient) {
        this.byPatient = byPatient;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
