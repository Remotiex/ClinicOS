package com.remotiex.clinicos.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.remotiex.clinicos.domain.enumeration.BookingSource;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Booking = visit: one row through the whole state machine.
 */
@Entity
@Table(name = "booking")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "booking")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Booking implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Long)
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "state", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private BookingState state;

    @Column(name = "queue_number")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Integer)
    private Integer queueNumber;

    @Column(name = "queue_position")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Integer)
    private Integer queuePosition;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private BookingSource source;

    @NotNull
    @Column(name = "is_overbook", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Boolean)
    private Boolean isOverbook;

    @Column(name = "is_skipped")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Boolean)
    private Boolean isSkipped;

    @Size(max = 255)
    @Column(name = "cancellation_reason", length = 255)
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
    private String cancellationReason;

    @Column(name = "expires_at")
    @org.springframework.data.elasticsearch.annotations.Field(
        type = org.springframework.data.elasticsearch.annotations.FieldType.Date,
        format = org.springframework.data.elasticsearch.annotations.DateFormat.date_time
    )
    private Instant expiresAt;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "client_id", length = 36, unique = true)
    private UUID clientId;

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

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "clinic" }, allowSetters = true)
    private PatientAccount account;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "clinic", "doctorMember" }, allowSetters = true)
    private ServiceItem visitTypeService;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "clinic", "shiftInstance", "profile", "account", "visitTypeService", "parentBooking", "policyVersion" },
        allowSetters = true
    )
    private Booking parentBooking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "clinic" }, allowSetters = true)
    private ClinicPolicy policyVersion;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Booking id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BookingState getState() {
        return this.state;
    }

    public Booking state(BookingState state) {
        this.setState(state);
        return this;
    }

    public void setState(BookingState state) {
        this.state = state;
    }

    public Integer getQueueNumber() {
        return this.queueNumber;
    }

    public Booking queueNumber(Integer queueNumber) {
        this.setQueueNumber(queueNumber);
        return this;
    }

    public void setQueueNumber(Integer queueNumber) {
        this.queueNumber = queueNumber;
    }

    public Integer getQueuePosition() {
        return this.queuePosition;
    }

    public Booking queuePosition(Integer queuePosition) {
        this.setQueuePosition(queuePosition);
        return this;
    }

    public void setQueuePosition(Integer queuePosition) {
        this.queuePosition = queuePosition;
    }

    public BookingSource getSource() {
        return this.source;
    }

    public Booking source(BookingSource source) {
        this.setSource(source);
        return this;
    }

    public void setSource(BookingSource source) {
        this.source = source;
    }

    public Boolean getIsOverbook() {
        return this.isOverbook;
    }

    public Booking isOverbook(Boolean isOverbook) {
        this.setIsOverbook(isOverbook);
        return this;
    }

    public void setIsOverbook(Boolean isOverbook) {
        this.isOverbook = isOverbook;
    }

    public Boolean getIsSkipped() {
        return this.isSkipped;
    }

    public Booking isSkipped(Boolean isSkipped) {
        this.setIsSkipped(isSkipped);
        return this;
    }

    public void setIsSkipped(Boolean isSkipped) {
        this.isSkipped = isSkipped;
    }

    public String getCancellationReason() {
        return this.cancellationReason;
    }

    public Booking cancellationReason(String cancellationReason) {
        this.setCancellationReason(cancellationReason);
        return this;
    }

    public void setCancellationReason(String cancellationReason) {
        this.cancellationReason = cancellationReason;
    }

    public Instant getExpiresAt() {
        return this.expiresAt;
    }

    public Booking expiresAt(Instant expiresAt) {
        this.setExpiresAt(expiresAt);
        return this;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public UUID getClientId() {
        return this.clientId;
    }

    public Booking clientId(UUID clientId) {
        this.setClientId(clientId);
        return this;
    }

    public void setClientId(UUID clientId) {
        this.clientId = clientId;
    }

    public Clinic getClinic() {
        return this.clinic;
    }

    public void setClinic(Clinic clinic) {
        this.clinic = clinic;
    }

    public Booking clinic(Clinic clinic) {
        this.setClinic(clinic);
        return this;
    }

    public ShiftInstance getShiftInstance() {
        return this.shiftInstance;
    }

    public void setShiftInstance(ShiftInstance shiftInstance) {
        this.shiftInstance = shiftInstance;
    }

    public Booking shiftInstance(ShiftInstance shiftInstance) {
        this.setShiftInstance(shiftInstance);
        return this;
    }

    public PatientProfile getProfile() {
        return this.profile;
    }

    public void setProfile(PatientProfile patientProfile) {
        this.profile = patientProfile;
    }

    public Booking profile(PatientProfile patientProfile) {
        this.setProfile(patientProfile);
        return this;
    }

    public PatientAccount getAccount() {
        return this.account;
    }

    public void setAccount(PatientAccount patientAccount) {
        this.account = patientAccount;
    }

    public Booking account(PatientAccount patientAccount) {
        this.setAccount(patientAccount);
        return this;
    }

    public ServiceItem getVisitTypeService() {
        return this.visitTypeService;
    }

    public void setVisitTypeService(ServiceItem serviceItem) {
        this.visitTypeService = serviceItem;
    }

    public Booking visitTypeService(ServiceItem serviceItem) {
        this.setVisitTypeService(serviceItem);
        return this;
    }

    public Booking getParentBooking() {
        return this.parentBooking;
    }

    public void setParentBooking(Booking booking) {
        this.parentBooking = booking;
    }

    public Booking parentBooking(Booking booking) {
        this.setParentBooking(booking);
        return this;
    }

    public ClinicPolicy getPolicyVersion() {
        return this.policyVersion;
    }

    public void setPolicyVersion(ClinicPolicy clinicPolicy) {
        this.policyVersion = clinicPolicy;
    }

    public Booking policyVersion(ClinicPolicy clinicPolicy) {
        this.setPolicyVersion(clinicPolicy);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Booking)) {
            return false;
        }
        return getId() != null && getId().equals(((Booking) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Booking{" +
            "id=" + getId() +
            ", state='" + getState() + "'" +
            ", queueNumber=" + getQueueNumber() +
            ", queuePosition=" + getQueuePosition() +
            ", source='" + getSource() + "'" +
            ", isOverbook='" + getIsOverbook() + "'" +
            ", isSkipped='" + getIsSkipped() + "'" +
            ", cancellationReason='" + getCancellationReason() + "'" +
            ", expiresAt='" + getExpiresAt() + "'" +
            ", clientId='" + getClientId() + "'" +
            "}";
    }
}
