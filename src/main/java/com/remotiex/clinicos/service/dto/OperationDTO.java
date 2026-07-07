package com.remotiex.clinicos.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link com.remotiex.clinicos.domain.Operation} entity.
 */
@Schema(description = "FR-60..63: hospital operations. Patient is free text; fee is personal, never in any clinic ledger.")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class OperationDTO implements Serializable {

    private Long id;

    @NotNull
    private Instant startsAt;

    @Min(value = 5)
    private Integer durationMin;

    @Size(max = 120)
    private String operationType;

    @Size(max = 120)
    private String patientName;

    @DecimalMin(value = "0")
    private BigDecimal fee;

    @Lob
    private String notes;

    private UUID clientId;

    @NotNull
    private UserProfileDTO ownerProfile;

    @NotNull
    private ExternalLocationDTO location;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getStartsAt() {
        return startsAt;
    }

    public void setStartsAt(Instant startsAt) {
        this.startsAt = startsAt;
    }

    public Integer getDurationMin() {
        return durationMin;
    }

    public void setDurationMin(Integer durationMin) {
        this.durationMin = durationMin;
    }

    public String getOperationType() {
        return operationType;
    }

    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public UUID getClientId() {
        return clientId;
    }

    public void setClientId(UUID clientId) {
        this.clientId = clientId;
    }

    public UserProfileDTO getOwnerProfile() {
        return ownerProfile;
    }

    public void setOwnerProfile(UserProfileDTO ownerProfile) {
        this.ownerProfile = ownerProfile;
    }

    public ExternalLocationDTO getLocation() {
        return location;
    }

    public void setLocation(ExternalLocationDTO location) {
        this.location = location;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OperationDTO)) {
            return false;
        }

        OperationDTO operationDTO = (OperationDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, operationDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "OperationDTO{" +
            "id=" + getId() +
            ", startsAt='" + getStartsAt() + "'" +
            ", durationMin=" + getDurationMin() +
            ", operationType='" + getOperationType() + "'" +
            ", patientName='" + getPatientName() + "'" +
            ", fee=" + getFee() +
            ", notes='" + getNotes() + "'" +
            ", clientId='" + getClientId() + "'" +
            ", ownerProfile=" + getOwnerProfile() +
            ", location=" + getLocation() +
            "}";
    }
}
