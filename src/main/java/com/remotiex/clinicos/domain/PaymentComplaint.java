package com.remotiex.clinicos.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.remotiex.clinicos.domain.enumeration.ComplaintStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * FR-58: visible to OWNER role only — enforce in service layer.
 */
@Schema(description = "FR-58: visible to OWNER role only — enforce in service layer.")
@Entity
@Table(name = "payment_complaint")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PaymentComplaint implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "claimed_amount", precision = 21, scale = 2, nullable = false)
    private BigDecimal claimedAmount;

    @Size(max = 500)
    @Column(name = "note", length = 500)
    private String note;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ComplaintStatus status;

    @NotNull
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    /**
     * Empty while the complaint is open.
     */
    @Schema(description = "Empty while the complaint is open.")
    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @ManyToOne(optional = false)
    @NotNull
    private Clinic clinic;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "clinic", "payment", "supersedesReceipt", "message" }, allowSetters = true)
    private Receipt receipt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "internalUser" }, allowSetters = true)
    private UserProfile resolvedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "clinic", "booking", "shiftInstance", "reversesTransaction", "createdBy" }, allowSetters = true)
    private LedgerTransaction resolutionTransaction;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public PaymentComplaint id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getClaimedAmount() {
        return this.claimedAmount;
    }

    public PaymentComplaint claimedAmount(BigDecimal claimedAmount) {
        this.setClaimedAmount(claimedAmount);
        return this;
    }

    public void setClaimedAmount(BigDecimal claimedAmount) {
        this.claimedAmount = claimedAmount;
    }

    public String getNote() {
        return this.note;
    }

    public PaymentComplaint note(String note) {
        this.setNote(note);
        return this;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public ComplaintStatus getStatus() {
        return this.status;
    }

    public PaymentComplaint status(ComplaintStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(ComplaintStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }

    public PaymentComplaint createdAt(Instant createdAt) {
        this.setCreatedAt(createdAt);
        return this;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getResolvedAt() {
        return this.resolvedAt;
    }

    public PaymentComplaint resolvedAt(Instant resolvedAt) {
        this.setResolvedAt(resolvedAt);
        return this;
    }

    public void setResolvedAt(Instant resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public Clinic getClinic() {
        return this.clinic;
    }

    public void setClinic(Clinic clinic) {
        this.clinic = clinic;
    }

    public PaymentComplaint clinic(Clinic clinic) {
        this.setClinic(clinic);
        return this;
    }

    public Receipt getReceipt() {
        return this.receipt;
    }

    public void setReceipt(Receipt receipt) {
        this.receipt = receipt;
    }

    public PaymentComplaint receipt(Receipt receipt) {
        this.setReceipt(receipt);
        return this;
    }

    public UserProfile getResolvedBy() {
        return this.resolvedBy;
    }

    public void setResolvedBy(UserProfile userProfile) {
        this.resolvedBy = userProfile;
    }

    public PaymentComplaint resolvedBy(UserProfile userProfile) {
        this.setResolvedBy(userProfile);
        return this;
    }

    public LedgerTransaction getResolutionTransaction() {
        return this.resolutionTransaction;
    }

    public void setResolutionTransaction(LedgerTransaction ledgerTransaction) {
        this.resolutionTransaction = ledgerTransaction;
    }

    public PaymentComplaint resolutionTransaction(LedgerTransaction ledgerTransaction) {
        this.setResolutionTransaction(ledgerTransaction);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PaymentComplaint)) {
            return false;
        }
        return getId() != null && getId().equals(((PaymentComplaint) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PaymentComplaint{" +
            "id=" + getId() +
            ", claimedAmount=" + getClaimedAmount() +
            ", note='" + getNote() + "'" +
            ", status='" + getStatus() + "'" +
            ", createdAt='" + getCreatedAt() + "'" +
            ", resolvedAt='" + getResolvedAt() + "'" +
            "}";
    }
}
