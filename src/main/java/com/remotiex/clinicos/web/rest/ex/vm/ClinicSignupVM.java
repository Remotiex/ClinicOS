package com.remotiex.clinicos.web.rest.ex.vm;

import com.remotiex.clinicos.domain.enumeration.ConfirmationMode;
import com.remotiex.clinicos.domain.enumeration.QueuePolicy;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request body for self-serve clinic owner signup ({@code POST /api/ex/onboarding}).
 *
 * <p>Phone verification (OTP) is intentionally deferred to a later verify API; a temporary password
 * is captured so the owner can log in via the standard {@code /api/authenticate} endpoint for now.
 */
public class ClinicSignupVM {

    // --- Owner ---
    @NotBlank
    @Size(max = 100)
    private String ownerFullName;

    @NotBlank
    @Size(max = 30)
    private String ownerPhone;

    @NotBlank
    @Size(min = 4, max = 100)
    private String password;

    // --- Clinic ---
    @NotBlank
    @Size(max = 120)
    private String clinicName;

    @Size(max = 120)
    private String specialty;

    @Size(max = 255)
    private String address;

    @Size(max = 30)
    private String clinicPhone;

    @Size(max = 30)
    private String whatsappNumber;

    private ConfirmationMode confirmationMode;

    private QueuePolicy queuePolicy;

    /** The owner is also a doctor in this clinic. */
    private boolean treatsPatients;

    /** The code of the package they clicked on the landing page. Only a hint: they choose one before the trial ends. */
    @Size(max = 40)
    private String plan;

    public String getOwnerFullName() {
        return ownerFullName;
    }

    public void setOwnerFullName(String ownerFullName) {
        this.ownerFullName = ownerFullName;
    }

    public String getOwnerPhone() {
        return ownerPhone;
    }

    public void setOwnerPhone(String ownerPhone) {
        this.ownerPhone = ownerPhone;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getClinicName() {
        return clinicName;
    }

    public void setClinicName(String clinicName) {
        this.clinicName = clinicName;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getClinicPhone() {
        return clinicPhone;
    }

    public void setClinicPhone(String clinicPhone) {
        this.clinicPhone = clinicPhone;
    }

    public String getWhatsappNumber() {
        return whatsappNumber;
    }

    public void setWhatsappNumber(String whatsappNumber) {
        this.whatsappNumber = whatsappNumber;
    }

    public ConfirmationMode getConfirmationMode() {
        return confirmationMode;
    }

    public void setConfirmationMode(ConfirmationMode confirmationMode) {
        this.confirmationMode = confirmationMode;
    }

    public QueuePolicy getQueuePolicy() {
        return queuePolicy;
    }

    public void setQueuePolicy(QueuePolicy queuePolicy) {
        this.queuePolicy = queuePolicy;
    }

    public String getPlan() {
        return plan;
    }

    public void setPlan(String plan) {
        this.plan = plan;
    }

    public boolean isTreatsPatients() {
        return treatsPatients;
    }

    public void setTreatsPatients(boolean treatsPatients) {
        this.treatsPatients = treatsPatients;
    }
}
