package com.remotiex.clinicos.service.dto;

import com.remotiex.clinicos.domain.enumeration.ConfirmationMode;
import com.remotiex.clinicos.domain.enumeration.FirstVisitFeeScope;
import com.remotiex.clinicos.domain.enumeration.QueuePolicy;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.remotiex.clinicos.domain.Clinic} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ClinicDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 120)
    private String name;

    @NotNull
    @Size(max = 60)
    private String slug;

    @Size(max = 80)
    private String specialty;

    @Size(max = 255)
    private String address;

    @Size(max = 20)
    private String phone;

    @Size(max = 20)
    private String whatsappNumber;

    @NotNull
    private ConfirmationMode confirmationMode;

    @NotNull
    private QueuePolicy queuePolicy;

    @NotNull
    private FirstVisitFeeScope firstVisitFeeScope;

    @Min(value = 5)
    private Integer pendingTtlMinutes;

    @Min(value = 0)
    private Integer noShowAutoHours;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ClinicDTO)) {
            return false;
        }

        ClinicDTO clinicDTO = (ClinicDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, clinicDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ClinicDTO{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", slug='" + getSlug() + "'" +
            ", specialty='" + getSpecialty() + "'" +
            ", address='" + getAddress() + "'" +
            ", phone='" + getPhone() + "'" +
            ", whatsappNumber='" + getWhatsappNumber() + "'" +
            ", confirmationMode='" + getConfirmationMode() + "'" +
            ", queuePolicy='" + getQueuePolicy() + "'" +
            ", firstVisitFeeScope='" + getFirstVisitFeeScope() + "'" +
            ", pendingTtlMinutes=" + getPendingTtlMinutes() +
            ", noShowAutoHours=" + getNoShowAutoHours() +
            "}";
    }
}
