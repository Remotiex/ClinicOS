package com.remotiex.clinicos.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.remotiex.clinicos.domain.enumeration.SubstitutionResponse;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * FR-43: booking stays CONFIRMED while the patient decides stay/cancel.
 */
@Entity
@Table(name = "substitution_offer")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "substitutionoffer")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SubstitutionOffer implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Long)
    private Long id;

    @Column(name = "price_delta", precision = 21, scale = 2)
    private BigDecimal priceDelta;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "response", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private SubstitutionResponse response;

    @Column(name = "responded_at")
    @org.springframework.data.elasticsearch.annotations.Field(
        type = org.springframework.data.elasticsearch.annotations.FieldType.Date,
        format = org.springframework.data.elasticsearch.annotations.DateFormat.date_time
    )
    private Instant respondedAt;

    @ManyToOne(optional = false)
    @NotNull
    private Clinic clinic;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(
        value = { "clinic", "shiftInstance", "profile", "account", "visitTypeService", "parentBooking", "policyVersion" },
        allowSetters = true
    )
    private Booking booking;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "clinic", "template", "doctorMember", "substituteMember" }, allowSetters = true)
    private ShiftInstance shiftInstance;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "clinic", "userProfile" }, allowSetters = true)
    private ClinicMember substituteMember;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public SubstitutionOffer id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getPriceDelta() {
        return this.priceDelta;
    }

    public SubstitutionOffer priceDelta(BigDecimal priceDelta) {
        this.setPriceDelta(priceDelta);
        return this;
    }

    public void setPriceDelta(BigDecimal priceDelta) {
        this.priceDelta = priceDelta;
    }

    public SubstitutionResponse getResponse() {
        return this.response;
    }

    public SubstitutionOffer response(SubstitutionResponse response) {
        this.setResponse(response);
        return this;
    }

    public void setResponse(SubstitutionResponse response) {
        this.response = response;
    }

    public Instant getRespondedAt() {
        return this.respondedAt;
    }

    public SubstitutionOffer respondedAt(Instant respondedAt) {
        this.setRespondedAt(respondedAt);
        return this;
    }

    public void setRespondedAt(Instant respondedAt) {
        this.respondedAt = respondedAt;
    }

    public Clinic getClinic() {
        return this.clinic;
    }

    public void setClinic(Clinic clinic) {
        this.clinic = clinic;
    }

    public SubstitutionOffer clinic(Clinic clinic) {
        this.setClinic(clinic);
        return this;
    }

    public Booking getBooking() {
        return this.booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public SubstitutionOffer booking(Booking booking) {
        this.setBooking(booking);
        return this;
    }

    public ShiftInstance getShiftInstance() {
        return this.shiftInstance;
    }

    public void setShiftInstance(ShiftInstance shiftInstance) {
        this.shiftInstance = shiftInstance;
    }

    public SubstitutionOffer shiftInstance(ShiftInstance shiftInstance) {
        this.setShiftInstance(shiftInstance);
        return this;
    }

    public ClinicMember getSubstituteMember() {
        return this.substituteMember;
    }

    public void setSubstituteMember(ClinicMember clinicMember) {
        this.substituteMember = clinicMember;
    }

    public SubstitutionOffer substituteMember(ClinicMember clinicMember) {
        this.setSubstituteMember(clinicMember);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SubstitutionOffer)) {
            return false;
        }
        return getId() != null && getId().equals(((SubstitutionOffer) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SubstitutionOffer{" +
            "id=" + getId() +
            ", priceDelta=" + getPriceDelta() +
            ", response='" + getResponse() + "'" +
            ", respondedAt='" + getRespondedAt() + "'" +
            "}";
    }
}
