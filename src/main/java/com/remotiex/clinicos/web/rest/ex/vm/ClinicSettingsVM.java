package com.remotiex.clinicos.web.rest.ex.vm;

import com.remotiex.clinicos.domain.enumeration.ConfirmationMode;
import com.remotiex.clinicos.domain.enumeration.FirstVisitFeeScope;
import com.remotiex.clinicos.domain.enumeration.QueuePolicy;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Full-replace update of a clinic's profile and configuration (owner only). */
public class ClinicSettingsVM {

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
    private FirstVisitFeeScope firstVisitFeeScope;

    @Min(1)
    private Integer pendingTtlMinutes;

    @Min(0)
    private Integer noShowAutoHours;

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

    public FirstVisitFeeScope getFirstVisitFeeScope() {
        return firstVisitFeeScope;
    }

    public void setFirstVisitFeeScope(FirstVisitFeeScope firstVisitFeeScope) {
        this.firstVisitFeeScope = firstVisitFeeScope;
    }

    public Integer getPendingTtlMinutes() {
        return pendingTtlMinutes;
    }

    public void setPendingTtlMinutes(Integer pendingTtlMinutes) {
        this.pendingTtlMinutes = pendingTtlMinutes;
    }

    public Integer getNoShowAutoHours() {
        return noShowAutoHours;
    }

    public void setNoShowAutoHours(Integer noShowAutoHours) {
        this.noShowAutoHours = noShowAutoHours;
    }
}
