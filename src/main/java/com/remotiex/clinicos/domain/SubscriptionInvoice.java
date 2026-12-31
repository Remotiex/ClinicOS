package com.remotiex.clinicos.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.remotiex.clinicos.domain.enumeration.SubscriptionInvoiceKind;
import com.remotiex.clinicos.domain.enumeration.SubscriptionInvoiceStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A SubscriptionInvoice.
 */
@Entity
@Table(name = "subscription_invoice")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SubscriptionInvoice implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "kind", nullable = false)
    private SubscriptionInvoiceKind kind;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private SubscriptionInvoiceStatus status;

    @NotNull
    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;

    /**
     * The first day after the period.
     */
    @Schema(description = "The first day after the period.", required = true)
    @NotNull
    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "net_amount", precision = 21, scale = 2, nullable = false)
    private BigDecimal netAmount;

    /**
     * Percent, such as 14.
     */
    @Schema(description = "Percent, such as 14.", required = true)
    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "vat_rate", precision = 21, scale = 2, nullable = false)
    private BigDecimal vatRate;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "vat_amount", precision = 21, scale = 2, nullable = false)
    private BigDecimal vatAmount;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "total_amount", precision = 21, scale = 2, nullable = false)
    private BigDecimal totalAmount;

    /**
     * Subscription, kind and first day: one invoice for each. Empty once voided, so it can be issued again.
     */
    @Schema(description = "Subscription, kind and first day: one invoice for each. Empty once voided, so it can be issued again.")
    @Size(max = 60)
    @Column(name = "period_key", length = 60, unique = true)
    private String periodKey;

    @NotNull
    @Column(name = "issued_at", nullable = false)
    private Instant issuedAt;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "clinic", "planVersion", "nextVersion", "wantedPlan" }, allowSetters = true)
    private ClinicSubscription subscription;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "plan" }, allowSetters = true)
    private SubscriptionPlanVersion planVersion;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public SubscriptionInvoice id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public SubscriptionInvoiceKind getKind() {
        return this.kind;
    }

    public SubscriptionInvoice kind(SubscriptionInvoiceKind kind) {
        this.setKind(kind);
        return this;
    }

    public void setKind(SubscriptionInvoiceKind kind) {
        this.kind = kind;
    }

    public SubscriptionInvoiceStatus getStatus() {
        return this.status;
    }

    public SubscriptionInvoice status(SubscriptionInvoiceStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(SubscriptionInvoiceStatus status) {
        this.status = status;
    }

    public LocalDate getPeriodStart() {
        return this.periodStart;
    }

    public SubscriptionInvoice periodStart(LocalDate periodStart) {
        this.setPeriodStart(periodStart);
        return this;
    }

    public void setPeriodStart(LocalDate periodStart) {
        this.periodStart = periodStart;
    }

    public LocalDate getPeriodEnd() {
        return this.periodEnd;
    }

    public SubscriptionInvoice periodEnd(LocalDate periodEnd) {
        this.setPeriodEnd(periodEnd);
        return this;
    }

    public void setPeriodEnd(LocalDate periodEnd) {
        this.periodEnd = periodEnd;
    }

    public BigDecimal getNetAmount() {
        return this.netAmount;
    }

    public SubscriptionInvoice netAmount(BigDecimal netAmount) {
        this.setNetAmount(netAmount);
        return this;
    }

    public void setNetAmount(BigDecimal netAmount) {
        this.netAmount = netAmount;
    }

    public BigDecimal getVatRate() {
        return this.vatRate;
    }

    public SubscriptionInvoice vatRate(BigDecimal vatRate) {
        this.setVatRate(vatRate);
        return this;
    }

    public void setVatRate(BigDecimal vatRate) {
        this.vatRate = vatRate;
    }

    public BigDecimal getVatAmount() {
        return this.vatAmount;
    }

    public SubscriptionInvoice vatAmount(BigDecimal vatAmount) {
        this.setVatAmount(vatAmount);
        return this;
    }

    public void setVatAmount(BigDecimal vatAmount) {
        this.vatAmount = vatAmount;
    }

    public BigDecimal getTotalAmount() {
        return this.totalAmount;
    }

    public SubscriptionInvoice totalAmount(BigDecimal totalAmount) {
        this.setTotalAmount(totalAmount);
        return this;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getPeriodKey() {
        return this.periodKey;
    }

    public SubscriptionInvoice periodKey(String periodKey) {
        this.setPeriodKey(periodKey);
        return this;
    }

    public void setPeriodKey(String periodKey) {
        this.periodKey = periodKey;
    }

    public Instant getIssuedAt() {
        return this.issuedAt;
    }

    public SubscriptionInvoice issuedAt(Instant issuedAt) {
        this.setIssuedAt(issuedAt);
        return this;
    }

    public void setIssuedAt(Instant issuedAt) {
        this.issuedAt = issuedAt;
    }

    public ClinicSubscription getSubscription() {
        return this.subscription;
    }

    public void setSubscription(ClinicSubscription clinicSubscription) {
        this.subscription = clinicSubscription;
    }

    public SubscriptionInvoice subscription(ClinicSubscription clinicSubscription) {
        this.setSubscription(clinicSubscription);
        return this;
    }

    public SubscriptionPlanVersion getPlanVersion() {
        return this.planVersion;
    }

    public void setPlanVersion(SubscriptionPlanVersion subscriptionPlanVersion) {
        this.planVersion = subscriptionPlanVersion;
    }

    public SubscriptionInvoice planVersion(SubscriptionPlanVersion subscriptionPlanVersion) {
        this.setPlanVersion(subscriptionPlanVersion);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SubscriptionInvoice)) {
            return false;
        }
        return getId() != null && getId().equals(((SubscriptionInvoice) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SubscriptionInvoice{" +
            "id=" + getId() +
            ", kind='" + getKind() + "'" +
            ", status='" + getStatus() + "'" +
            ", periodStart='" + getPeriodStart() + "'" +
            ", periodEnd='" + getPeriodEnd() + "'" +
            ", netAmount=" + getNetAmount() +
            ", vatRate=" + getVatRate() +
            ", vatAmount=" + getVatAmount() +
            ", totalAmount=" + getTotalAmount() +
            ", periodKey='" + getPeriodKey() + "'" +
            ", issuedAt='" + getIssuedAt() + "'" +
            "}";
    }
}
