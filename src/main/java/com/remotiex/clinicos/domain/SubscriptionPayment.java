package com.remotiex.clinicos.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.remotiex.clinicos.domain.enumeration.SubscriptionPaymentMethod;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A SubscriptionPayment.
 */
@Entity
@Table(name = "subscription_payment")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SubscriptionPayment implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "method", nullable = false)
    private SubscriptionPaymentMethod method;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "amount", precision = 21, scale = 2, nullable = false)
    private BigDecimal amount;

    @Size(max = 100)
    @Column(name = "reference", length = 100)
    private String reference;

    @NotNull
    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    @NotNull
    @Size(max = 50)
    @Column(name = "recorded_by", length = 50, nullable = false)
    private String recordedBy;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "subscription", "planVersion" }, allowSetters = true)
    private SubscriptionInvoice invoice;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public SubscriptionPayment id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public SubscriptionPaymentMethod getMethod() {
        return this.method;
    }

    public SubscriptionPayment method(SubscriptionPaymentMethod method) {
        this.setMethod(method);
        return this;
    }

    public void setMethod(SubscriptionPaymentMethod method) {
        this.method = method;
    }

    public BigDecimal getAmount() {
        return this.amount;
    }

    public SubscriptionPayment amount(BigDecimal amount) {
        this.setAmount(amount);
        return this;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getReference() {
        return this.reference;
    }

    public SubscriptionPayment reference(String reference) {
        this.setReference(reference);
        return this;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public Instant getRecordedAt() {
        return this.recordedAt;
    }

    public SubscriptionPayment recordedAt(Instant recordedAt) {
        this.setRecordedAt(recordedAt);
        return this;
    }

    public void setRecordedAt(Instant recordedAt) {
        this.recordedAt = recordedAt;
    }

    public String getRecordedBy() {
        return this.recordedBy;
    }

    public SubscriptionPayment recordedBy(String recordedBy) {
        this.setRecordedBy(recordedBy);
        return this;
    }

    public void setRecordedBy(String recordedBy) {
        this.recordedBy = recordedBy;
    }

    public SubscriptionInvoice getInvoice() {
        return this.invoice;
    }

    public void setInvoice(SubscriptionInvoice subscriptionInvoice) {
        this.invoice = subscriptionInvoice;
    }

    public SubscriptionPayment invoice(SubscriptionInvoice subscriptionInvoice) {
        this.setInvoice(subscriptionInvoice);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SubscriptionPayment)) {
            return false;
        }
        return getId() != null && getId().equals(((SubscriptionPayment) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SubscriptionPayment{" +
            "id=" + getId() +
            ", method='" + getMethod() + "'" +
            ", amount=" + getAmount() +
            ", reference='" + getReference() + "'" +
            ", recordedAt='" + getRecordedAt() + "'" +
            ", recordedBy='" + getRecordedBy() + "'" +
            "}";
    }
}
