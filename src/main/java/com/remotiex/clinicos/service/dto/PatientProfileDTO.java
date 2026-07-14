package com.remotiex.clinicos.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link com.remotiex.clinicos.domain.PatientProfile} entity.
 */
@Schema(description = "The person (FR-41 family profiles). History/no-shows are per profile.")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PatientProfileDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 120)
    private String fullName;

    @Min(value = 1900)
    @Max(value = 2030)
    private Integer birthYear;

    @Size(max = 10)
    private String gender;

    private UUID clientId;

    @Size(max = 40)
    private String fileNumber;

    @NotNull
    private ClinicDTO clinic;

    @NotNull
    private PatientAccountDTO account;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Integer getBirthYear() {
        return birthYear;
    }

    public void setBirthYear(Integer birthYear) {
        this.birthYear = birthYear;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public UUID getClientId() {
        return clientId;
    }

    public void setClientId(UUID clientId) {
        this.clientId = clientId;
    }

    public String getFileNumber() {
        return fileNumber;
    }

    public void setFileNumber(String fileNumber) {
        this.fileNumber = fileNumber;
    }

    public ClinicDTO getClinic() {
        return clinic;
    }

    public void setClinic(ClinicDTO clinic) {
        this.clinic = clinic;
    }

    public PatientAccountDTO getAccount() {
        return account;
    }

    public void setAccount(PatientAccountDTO account) {
        this.account = account;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PatientProfileDTO)) {
            return false;
        }

        PatientProfileDTO patientProfileDTO = (PatientProfileDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, patientProfileDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PatientProfileDTO{" +
            "id=" + getId() +
            ", fullName='" + getFullName() + "'" +
            ", birthYear=" + getBirthYear() +
            ", gender='" + getGender() + "'" +
            ", clientId='" + getClientId() + "'" +
            ", fileNumber='" + getFileNumber() + "'" +
            ", clinic=" + getClinic() +
            ", account=" + getAccount() +
            "}";
    }
}
