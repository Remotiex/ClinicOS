package com.remotiex.clinicos.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.remotiex.clinicos.domain.ClinicPolicy} entity.
 */
@Schema(description = "FR-34: versioned policy card; bookings reference the accepted version.")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ClinicPolicyDTO implements Serializable {

    private Long id;

    @NotNull
    @Min(value = 1)
    private Integer version;

    @Lob
    private String contentJson;

    @NotNull
    private Boolean active;

    @NotNull
    private ClinicDTO clinic;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public String getContentJson() {
        return contentJson;
    }

    public void setContentJson(String contentJson) {
        this.contentJson = contentJson;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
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
        if (!(o instanceof ClinicPolicyDTO)) {
            return false;
        }

        ClinicPolicyDTO clinicPolicyDTO = (ClinicPolicyDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, clinicPolicyDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ClinicPolicyDTO{" +
            "id=" + getId() +
            ", version=" + getVersion() +
            ", contentJson='" + getContentJson() + "'" +
            ", active='" + getActive() + "'" +
            ", clinic=" + getClinic() +
            "}";
    }
}
