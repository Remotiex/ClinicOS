package com.remotiex.clinicos.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.remotiex.clinicos.domain.enumeration.TransactionKind;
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
 * A LedgerTransaction.
 */
@Entity
@Table(name = "ledger_transaction")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "ledgertransaction")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class LedgerTransaction implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Long)
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "kind", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private TransactionKind kind;

    @Size(max = 255)
    @Column(name = "override_reason", length = 255)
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
    private String overrideReason;

    @NotNull
    @Column(name = "at", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(
        type = org.springframework.data.elasticsearch.annotations.FieldType.Date,
        format = org.springframework.data.elasticsearch.annotations.DateFormat.date_time
    )
    private Instant at;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "client_id", length = 36, unique = true)
    private UUID clientId;

    @ManyToOne(optional = false)
    @NotNull
    private Clinic clinic;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "clinic", "shiftInstance", "profile", "account", "visitTypeService", "parentBooking", "policyVersion" },
        allowSetters = true
    )
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "clinic", "template", "doctorMember", "substituteMember" }, allowSetters = true)
    private ShiftInstance shiftInstance;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "clinic", "booking", "shiftInstance", "reversesTransaction", "createdBy" }, allowSetters = true)
    private LedgerTransaction reversesTransaction;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "internalUser" }, allowSetters = true)
    private UserProfile createdBy;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public LedgerTransaction id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TransactionKind getKind() {
        return this.kind;
    }

    public LedgerTransaction kind(TransactionKind kind) {
        this.setKind(kind);
        return this;
    }

    public void setKind(TransactionKind kind) {
        this.kind = kind;
    }

    public String getOverrideReason() {
        return this.overrideReason;
    }

    public LedgerTransaction overrideReason(String overrideReason) {
        this.setOverrideReason(overrideReason);
        return this;
    }

    public void setOverrideReason(String overrideReason) {
        this.overrideReason = overrideReason;
    }

    public Instant getAt() {
        return this.at;
    }

    public LedgerTransaction at(Instant at) {
        this.setAt(at);
        return this;
    }

    public void setAt(Instant at) {
        this.at = at;
    }

    public UUID getClientId() {
        return this.clientId;
    }

    public LedgerTransaction clientId(UUID clientId) {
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

    public LedgerTransaction clinic(Clinic clinic) {
        this.setClinic(clinic);
        return this;
    }

    public Booking getBooking() {
        return this.booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public LedgerTransaction booking(Booking booking) {
        this.setBooking(booking);
        return this;
    }

    public ShiftInstance getShiftInstance() {
        return this.shiftInstance;
    }

    public void setShiftInstance(ShiftInstance shiftInstance) {
        this.shiftInstance = shiftInstance;
    }

    public LedgerTransaction shiftInstance(ShiftInstance shiftInstance) {
        this.setShiftInstance(shiftInstance);
        return this;
    }

    public LedgerTransaction getReversesTransaction() {
        return this.reversesTransaction;
    }

    public void setReversesTransaction(LedgerTransaction ledgerTransaction) {
        this.reversesTransaction = ledgerTransaction;
    }

    public LedgerTransaction reversesTransaction(LedgerTransaction ledgerTransaction) {
        this.setReversesTransaction(ledgerTransaction);
        return this;
    }

    public UserProfile getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(UserProfile userProfile) {
        this.createdBy = userProfile;
    }

    public LedgerTransaction createdBy(UserProfile userProfile) {
        this.setCreatedBy(userProfile);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LedgerTransaction)) {
            return false;
        }
        return getId() != null && getId().equals(((LedgerTransaction) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "LedgerTransaction{" +
            "id=" + getId() +
            ", kind='" + getKind() + "'" +
            ", overrideReason='" + getOverrideReason() + "'" +
            ", at='" + getAt() + "'" +
            ", clientId='" + getClientId() + "'" +
            "}";
    }
}
