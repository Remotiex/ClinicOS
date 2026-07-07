package com.remotiex.clinicos.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * FR-60..63: hospital operations. Patient is free text; fee is personal, never in any clinic ledger.
 */
@Entity
@Table(name = "operation")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "operation")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Operation implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Long)
    private Long id;

    @NotNull
    @Column(name = "starts_at", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(
        type = org.springframework.data.elasticsearch.annotations.FieldType.Date,
        format = org.springframework.data.elasticsearch.annotations.DateFormat.date_time
    )
    private Instant startsAt;

    @Min(value = 5)
    @Column(name = "duration_min")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Integer)
    private Integer durationMin;

    @Size(max = 120)
    @Column(name = "operation_type", length = 120)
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
    private String operationType;

    @Size(max = 120)
    @Column(name = "patient_name", length = 120)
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
    private String patientName;

    @DecimalMin(value = "0")
    @Column(name = "fee", precision = 21, scale = 2)
    private BigDecimal fee;

    @Lob
    @Column(name = "notes")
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
    private String notes;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "client_id", length = 36, unique = true)
    private UUID clientId;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "internalUser" }, allowSetters = true)
    private UserProfile ownerProfile;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "ownerProfile" }, allowSetters = true)
    private ExternalLocation location;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Operation id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getStartsAt() {
        return this.startsAt;
    }

    public Operation startsAt(Instant startsAt) {
        this.setStartsAt(startsAt);
        return this;
    }

    public void setStartsAt(Instant startsAt) {
        this.startsAt = startsAt;
    }

    public Integer getDurationMin() {
        return this.durationMin;
    }

    public Operation durationMin(Integer durationMin) {
        this.setDurationMin(durationMin);
        return this;
    }

    public void setDurationMin(Integer durationMin) {
        this.durationMin = durationMin;
    }

    public String getOperationType() {
        return this.operationType;
    }

    public Operation operationType(String operationType) {
        this.setOperationType(operationType);
        return this;
    }

    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }

    public String getPatientName() {
        return this.patientName;
    }

    public Operation patientName(String patientName) {
        this.setPatientName(patientName);
        return this;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public BigDecimal getFee() {
        return this.fee;
    }

    public Operation fee(BigDecimal fee) {
        this.setFee(fee);
        return this;
    }

    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }

    public String getNotes() {
        return this.notes;
    }

    public Operation notes(String notes) {
        this.setNotes(notes);
        return this;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public UUID getClientId() {
        return this.clientId;
    }

    public Operation clientId(UUID clientId) {
        this.setClientId(clientId);
        return this;
    }

    public void setClientId(UUID clientId) {
        this.clientId = clientId;
    }

    public UserProfile getOwnerProfile() {
        return this.ownerProfile;
    }

    public void setOwnerProfile(UserProfile userProfile) {
        this.ownerProfile = userProfile;
    }

    public Operation ownerProfile(UserProfile userProfile) {
        this.setOwnerProfile(userProfile);
        return this;
    }

    public ExternalLocation getLocation() {
        return this.location;
    }

    public void setLocation(ExternalLocation externalLocation) {
        this.location = externalLocation;
    }

    public Operation location(ExternalLocation externalLocation) {
        this.setLocation(externalLocation);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Operation)) {
            return false;
        }
        return getId() != null && getId().equals(((Operation) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Operation{" +
            "id=" + getId() +
            ", startsAt='" + getStartsAt() + "'" +
            ", durationMin=" + getDurationMin() +
            ", operationType='" + getOperationType() + "'" +
            ", patientName='" + getPatientName() + "'" +
            ", fee=" + getFee() +
            ", notes='" + getNotes() + "'" +
            ", clientId='" + getClientId() + "'" +
            "}";
    }
}
