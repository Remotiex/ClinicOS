package com.remotiex.clinicos.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.remotiex.clinicos.domain.PatientAccount} entity.
 */
@Schema(description = "The phone: OTP, blocking, policy acceptance. Unique per (clinic, phone) — add composite index post-gen.")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PatientAccountDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 20)
    private String phone;

    @NotNull
    private Boolean isBlocked;

    @Size(max = 255)
    private String blockReason;

    @NotNull
    private ClinicDTO clinic;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Boolean getIsBlocked() {
        return isBlocked;
    }

    public void setIsBlocked(Boolean isBlocked) {
        this.isBlocked = isBlocked;
    }

    public String getBlockReason() {
        return blockReason;
    }

    public void setBlockReason(String blockReason) {
        this.blockReason = blockReason;
    }

    public ClinicDTO getClinic() {
        return clinic;
    }

    public void setClinic(ClinicDTO clinic) {
        this.clinic = clinic;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PatientAccountDTO)) {
            return false;
        }

        PatientAccountDTO patientAccountDTO = (PatientAccountDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, patientAccountDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PatientAccountDTO{" +
            "id=" + getId() +
            ", phone='" + getPhone() + "'" +
            ", isBlocked='" + getIsBlocked() + "'" +
            ", blockReason='" + getBlockReason() + "'" +
            ", clinic=" + getClinic() +
            "}";
    }
}
