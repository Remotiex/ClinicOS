package com.remotiex.clinicos.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.remotiex.clinicos.domain.enumeration.CollectionBy;
import com.remotiex.clinicos.domain.enumeration.CompModel;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * Time-sliced; the agreement effective on the visit date drives posting-time allocation. paramsJson carries model params.
 */
@Entity
@Table(name = "compensation_agreement")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "compensationagreement")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class CompensationAgreement implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Long)
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "model", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private CompModel model;

    @Lob
    @Column(name = "params_json", nullable = false)
    @org.springframework.data.elasticsearch.annotations.MultiField(
        mainField = @org.springframework.data.elasticsearch.annotations.Field(
            type = org.springframework.data.elasticsearch.annotations.FieldType.Text
        ),
        otherFields = {
            @org.springframework.data.elasticsearch.annotations.InnerField(
                suffix = "keyword",
                type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword,
                ignoreAbove = 256
            ),
        }
    )
    private String paramsJson;

    @Enumerated(EnumType.STRING)
    @Column(name = "collection_by")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private CollectionBy collectionBy;

    @NotNull
    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;

    @Column(name = "effective_to")
    private LocalDate effectiveTo;

    @ManyToOne(optional = false)
    @NotNull
    private Clinic clinic;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "clinic", "userProfile" }, allowSetters = true)
    private ClinicMember doctorMember;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public CompensationAgreement id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CompModel getModel() {
        return this.model;
    }

    public CompensationAgreement model(CompModel model) {
        this.setModel(model);
        return this;
    }

    public void setModel(CompModel model) {
        this.model = model;
    }

    public String getParamsJson() {
        return this.paramsJson;
    }

    public CompensationAgreement paramsJson(String paramsJson) {
        this.setParamsJson(paramsJson);
        return this;
    }

    public void setParamsJson(String paramsJson) {
        this.paramsJson = paramsJson;
    }

    public CollectionBy getCollectionBy() {
        return this.collectionBy;
    }

    public CompensationAgreement collectionBy(CollectionBy collectionBy) {
        this.setCollectionBy(collectionBy);
        return this;
    }

    public void setCollectionBy(CollectionBy collectionBy) {
        this.collectionBy = collectionBy;
    }

    public LocalDate getEffectiveFrom() {
        return this.effectiveFrom;
    }

    public CompensationAgreement effectiveFrom(LocalDate effectiveFrom) {
        this.setEffectiveFrom(effectiveFrom);
        return this;
    }

    public void setEffectiveFrom(LocalDate effectiveFrom) {
        this.effectiveFrom = effectiveFrom;
    }

    public LocalDate getEffectiveTo() {
        return this.effectiveTo;
    }

    public CompensationAgreement effectiveTo(LocalDate effectiveTo) {
        this.setEffectiveTo(effectiveTo);
        return this;
    }

    public void setEffectiveTo(LocalDate effectiveTo) {
        this.effectiveTo = effectiveTo;
    }

    public Clinic getClinic() {
        return this.clinic;
    }

    public void setClinic(Clinic clinic) {
        this.clinic = clinic;
    }

    public CompensationAgreement clinic(Clinic clinic) {
        this.setClinic(clinic);
        return this;
    }

    public ClinicMember getDoctorMember() {
        return this.doctorMember;
    }

    public void setDoctorMember(ClinicMember clinicMember) {
        this.doctorMember = clinicMember;
    }

    public CompensationAgreement doctorMember(ClinicMember clinicMember) {
        this.setDoctorMember(clinicMember);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CompensationAgreement)) {
            return false;
        }
        return getId() != null && getId().equals(((CompensationAgreement) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "CompensationAgreement{" +
            "id=" + getId() +
            ", model='" + getModel() + "'" +
            ", paramsJson='" + getParamsJson() + "'" +
            ", collectionBy='" + getCollectionBy() + "'" +
            ", effectiveFrom='" + getEffectiveFrom() + "'" +
            ", effectiveTo='" + getEffectiveTo() + "'" +
            "}";
    }
}
