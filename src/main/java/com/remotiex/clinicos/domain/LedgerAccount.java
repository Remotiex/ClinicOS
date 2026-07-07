package com.remotiex.clinicos.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.remotiex.clinicos.domain.enumeration.LedgerAccountType;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A LedgerAccount.
 */
@Entity
@Table(name = "ledger_account")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "ledgeraccount")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class LedgerAccount implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Long)
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private LedgerAccountType type;

    @ManyToOne(optional = false)
    @NotNull
    private Clinic clinic;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "clinic", "userProfile" }, allowSetters = true)
    private ClinicMember doctorMember;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "clinic" }, allowSetters = true)
    private PatientAccount patientAccount;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public LedgerAccount id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LedgerAccountType getType() {
        return this.type;
    }

    public LedgerAccount type(LedgerAccountType type) {
        this.setType(type);
        return this;
    }

    public void setType(LedgerAccountType type) {
        this.type = type;
    }

    public Clinic getClinic() {
        return this.clinic;
    }

    public void setClinic(Clinic clinic) {
        this.clinic = clinic;
    }

    public LedgerAccount clinic(Clinic clinic) {
        this.setClinic(clinic);
        return this;
    }

    public ClinicMember getDoctorMember() {
        return this.doctorMember;
    }

    public void setDoctorMember(ClinicMember clinicMember) {
        this.doctorMember = clinicMember;
    }

    public LedgerAccount doctorMember(ClinicMember clinicMember) {
        this.setDoctorMember(clinicMember);
        return this;
    }

    public PatientAccount getPatientAccount() {
        return this.patientAccount;
    }

    public void setPatientAccount(PatientAccount patientAccount) {
        this.patientAccount = patientAccount;
    }

    public LedgerAccount patientAccount(PatientAccount patientAccount) {
        this.setPatientAccount(patientAccount);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LedgerAccount)) {
            return false;
        }
        return getId() != null && getId().equals(((LedgerAccount) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "LedgerAccount{" +
            "id=" + getId() +
            ", type='" + getType() + "'" +
            "}";
    }
}
