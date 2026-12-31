package com.remotiex.clinicos.web.rest.ex.vm;

import com.remotiex.clinicos.domain.enumeration.ConfirmationMode;
import com.remotiex.clinicos.domain.enumeration.QueuePolicy;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Create an additional clinic under the CURRENT authenticated owner's account (no new account).
 * Same clinic fields as signup, minus the owner/password (the caller is the owner).
 */
public class AddClinicVM {

    @NotBlank
    @Size(max = 120)
    private String name;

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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public boolean isTreatsPatients() {
        return treatsPatients;
    }

    public void setTreatsPatients(boolean treatsPatients) {
        this.treatsPatients = treatsPatients;
    }
}
