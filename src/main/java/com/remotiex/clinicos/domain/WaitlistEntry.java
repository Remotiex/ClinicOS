package com.remotiex.clinicos.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.remotiex.clinicos.domain.enumeration.WaitlistStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A WaitlistEntry.
 */
@Entity
@Table(name = "waitlist_entry")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "waitlistentry")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class WaitlistEntry implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Long)
    private Long id;

    @NotNull
    @Min(value = 1)
    @Column(name = "position", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Integer)
    private Integer position;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private WaitlistStatus status;

    @Column(name = "offer_expires_at")
    @org.springframework.data.elasticsearch.annotations.Field(
        type = org.springframework.data.elasticsearch.annotations.FieldType.Date,
        format = org.springframework.data.elasticsearch.annotations.DateFormat.date_time
    )
    private Instant offerExpiresAt;

    @ManyToOne(optional = false)
    @NotNull
    private Clinic clinic;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "clinic", "template", "doctorMember", "substituteMember" }, allowSetters = true)
    private ShiftInstance shiftInstance;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "clinic", "account" }, allowSetters = true)
    private PatientProfile profile;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public WaitlistEntry id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getPosition() {
        return this.position;
    }

    public WaitlistEntry position(Integer position) {
        this.setPosition(position);
        return this;
    }

    public void setPosition(Integer position) {
        this.position = position;
    }

    public WaitlistStatus getStatus() {
        return this.status;
    }

    public WaitlistEntry status(WaitlistStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(WaitlistStatus status) {
        this.status = status;
    }

    public Instant getOfferExpiresAt() {
        return this.offerExpiresAt;
    }

    public WaitlistEntry offerExpiresAt(Instant offerExpiresAt) {
        this.setOfferExpiresAt(offerExpiresAt);
        return this;
    }

    public void setOfferExpiresAt(Instant offerExpiresAt) {
        this.offerExpiresAt = offerExpiresAt;
    }

    public Clinic getClinic() {
        return this.clinic;
    }

    public void setClinic(Clinic clinic) {
        this.clinic = clinic;
    }

    public WaitlistEntry clinic(Clinic clinic) {
        this.setClinic(clinic);
        return this;
    }

    public ShiftInstance getShiftInstance() {
        return this.shiftInstance;
    }

    public void setShiftInstance(ShiftInstance shiftInstance) {
        this.shiftInstance = shiftInstance;
    }

    public WaitlistEntry shiftInstance(ShiftInstance shiftInstance) {
        this.setShiftInstance(shiftInstance);
        return this;
    }

    public PatientProfile getProfile() {
        return this.profile;
    }

    public void setProfile(PatientProfile patientProfile) {
        this.profile = patientProfile;
    }

    public WaitlistEntry profile(PatientProfile patientProfile) {
        this.setProfile(patientProfile);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof WaitlistEntry)) {
            return false;
        }
        return getId() != null && getId().equals(((WaitlistEntry) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "WaitlistEntry{" +
            "id=" + getId() +
            ", position=" + getPosition() +
            ", status='" + getStatus() + "'" +
            ", offerExpiresAt='" + getOfferExpiresAt() + "'" +
            "}";
    }
}
