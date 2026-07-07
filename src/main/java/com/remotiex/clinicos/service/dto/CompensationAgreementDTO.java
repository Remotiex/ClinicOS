package com.remotiex.clinicos.service.dto;

import com.remotiex.clinicos.domain.enumeration.CollectionBy;
import com.remotiex.clinicos.domain.enumeration.CompModel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link com.remotiex.clinicos.domain.CompensationAgreement} entity.
 */
@Schema(
    description = "Time-sliced; the agreement effective on the visit date drives posting-time allocation. paramsJson carries model params."
)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class CompensationAgreementDTO implements Serializable {

    private Long id;

    @NotNull
    private CompModel model;

    @Lob
    private String paramsJson;

    private CollectionBy collectionBy;

    @NotNull
    private LocalDate effectiveFrom;

    private LocalDate effectiveTo;

    @NotNull
    private ClinicDTO clinic;

    @NotNull
    private ClinicMemberDTO doctorMember;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CompModel getModel() {
        return model;
    }

    public void setModel(CompModel model) {
        this.model = model;
    }

    public String getParamsJson() {
        return paramsJson;
    }

    public void setParamsJson(String paramsJson) {
        this.paramsJson = paramsJson;
    }

    public CollectionBy getCollectionBy() {
        return collectionBy;
    }

    public void setCollectionBy(CollectionBy collectionBy) {
        this.collectionBy = collectionBy;
    }

    public LocalDate getEffectiveFrom() {
        return effectiveFrom;
    }

    public void setEffectiveFrom(LocalDate effectiveFrom) {
        this.effectiveFrom = effectiveFrom;
    }

    public LocalDate getEffectiveTo() {
        return effectiveTo;
    }

    public void setEffectiveTo(LocalDate effectiveTo) {
        this.effectiveTo = effectiveTo;
    }

    public ClinicDTO getClinic() {
        return clinic;
    }

    public void setClinic(ClinicDTO clinic) {
        this.clinic = clinic;
    }

    public ClinicMemberDTO getDoctorMember() {
        return doctorMember;
    }

    public void setDoctorMember(ClinicMemberDTO doctorMember) {
        this.doctorMember = doctorMember;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CompensationAgreementDTO)) {
            return false;
        }

        CompensationAgreementDTO compensationAgreementDTO = (CompensationAgreementDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, compensationAgreementDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "CompensationAgreementDTO{" +
            "id=" + getId() +
            ", model='" + getModel() + "'" +
            ", paramsJson='" + getParamsJson() + "'" +
            ", collectionBy='" + getCollectionBy() + "'" +
            ", effectiveFrom='" + getEffectiveFrom() + "'" +
            ", effectiveTo='" + getEffectiveTo() + "'" +
            ", clinic=" + getClinic() +
            ", doctorMember=" + getDoctorMember() +
            "}";
    }
}
