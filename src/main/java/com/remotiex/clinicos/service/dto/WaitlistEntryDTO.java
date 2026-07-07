package com.remotiex.clinicos.service.dto;

import com.remotiex.clinicos.domain.enumeration.WaitlistStatus;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.remotiex.clinicos.domain.WaitlistEntry} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class WaitlistEntryDTO implements Serializable {

    private Long id;

    @NotNull
    @Min(value = 1)
    private Integer position;

    @NotNull
    private WaitlistStatus status;

    private Instant offerExpiresAt;

    @NotNull
    private ClinicDTO clinic;

    @NotNull
    private ShiftInstanceDTO shiftInstance;

    @NotNull
    private PatientProfileDTO profile;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getPosition() {
        return position;
    }

    public void setPosition(Integer position) {
        this.position = position;
    }

    public WaitlistStatus getStatus() {
        return status;
    }

    public void setStatus(WaitlistStatus status) {
        this.status = status;
    }

    public Instant getOfferExpiresAt() {
        return offerExpiresAt;
    }

    public void setOfferExpiresAt(Instant offerExpiresAt) {
        this.offerExpiresAt = offerExpiresAt;
    }

    public ClinicDTO getClinic() {
        return clinic;
    }

    public void setClinic(ClinicDTO clinic) {
        this.clinic = clinic;
    }

    public ShiftInstanceDTO getShiftInstance() {
        return shiftInstance;
    }

    public void setShiftInstance(ShiftInstanceDTO shiftInstance) {
        this.shiftInstance = shiftInstance;
    }

    public PatientProfileDTO getProfile() {
        return profile;
    }

    public void setProfile(PatientProfileDTO profile) {
        this.profile = profile;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof WaitlistEntryDTO)) {
            return false;
        }

        WaitlistEntryDTO waitlistEntryDTO = (WaitlistEntryDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, waitlistEntryDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "WaitlistEntryDTO{" +
            "id=" + getId() +
            ", position=" + getPosition() +
            ", status='" + getStatus() + "'" +
            ", offerExpiresAt='" + getOfferExpiresAt() + "'" +
            ", clinic=" + getClinic() +
            ", shiftInstance=" + getShiftInstance() +
            ", profile=" + getProfile() +
            "}";
    }
}
