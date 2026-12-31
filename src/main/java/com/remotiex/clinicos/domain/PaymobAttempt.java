package com.remotiex.clinicos.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.remotiex.clinicos.domain.enumeration.PaymobPurpose;
import com.remotiex.clinicos.domain.enumeration.PaymobStatus;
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
 * One request for money to Paymob. Saved before Paymob is asked, so no charge can go unrecorded.
 */
@Schema(description = "One request for money to Paymob. Saved before Paymob is asked, so no charge can go unrecorded.")
@Entity
@Table(name = "paymob_attempt")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PaymobAttempt implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "purpose", nullable = false)
    private PaymobPurpose purpose;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PaymobStatus status;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "amount", precision = 21, scale = 2, nullable = false)
    private BigDecimal amount;

    /**
     * Our own reference. Paymob repeats it in its callback.
     */
    @Schema(description = "Our own reference. Paymob repeats it in its callback.", required = true)
    @NotNull
    @Size(max = 60)
    @Column(name = "reference", length = 60, nullable = false, unique = true)
    private String reference;

    @Size(max = 100)
    @Column(name = "paymob_intention_id", length = 100)
    private String paymobIntentionId;

    @Size(max = 40)
    @Column(name = "paymob_order_id", length = 40)
    private String paymobOrderId;

    @Size(max = 40)
    @Column(name = "paymob_transaction_id", length = 40)
    private String paymobTransactionId;

    /**
     * Paymob took money that pays for nothing here.
     */
    @Schema(description = "Paymob took money that pays for nothing here.", required = true)
    @NotNull
    @Column(name = "needs_refund", nullable = false)
    private Boolean needsRefund;

    @Size(max = 255)
    @Column(name = "error", length = 255)
    private String error;

    @NotNull
    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "settled_at")
    private Instant settledAt;

    /**
     * When the ClinicOS team was told that Paymob never confirmed this charge.
     */
    @Schema(description = "When the ClinicOS team was told that Paymob never confirmed this charge.")
    @Column(name = "reported_at")
    private Instant reportedAt;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "clinic", "planVersion", "nextVersion", "wantedPlan" }, allowSetters = true)
    private ClinicSubscription subscription;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "subscription", "planVersion" }, allowSetters = true)
    private SubscriptionInvoice invoice;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "subscription" }, allowSetters = true)
    private SubscriptionCard card;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public PaymobAttempt id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public PaymobPurpose getPurpose() {
        return this.purpose;
    }

    public PaymobAttempt purpose(PaymobPurpose purpose) {
        this.setPurpose(purpose);
        return this;
    }

    public void setPurpose(PaymobPurpose purpose) {
        this.purpose = purpose;
    }

    public PaymobStatus getStatus() {
        return this.status;
    }

    public PaymobAttempt status(PaymobStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(PaymobStatus status) {
        this.status = status;
    }

    public BigDecimal getAmount() {
        return this.amount;
    }

    public PaymobAttempt amount(BigDecimal amount) {
        this.setAmount(amount);
        return this;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getReference() {
        return this.reference;
    }

    public PaymobAttempt reference(String reference) {
        this.setReference(reference);
        return this;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public String getPaymobIntentionId() {
        return this.paymobIntentionId;
    }

    public PaymobAttempt paymobIntentionId(String paymobIntentionId) {
        this.setPaymobIntentionId(paymobIntentionId);
        return this;
    }

    public void setPaymobIntentionId(String paymobIntentionId) {
        this.paymobIntentionId = paymobIntentionId;
    }

    public String getPaymobOrderId() {
        return this.paymobOrderId;
    }

    public PaymobAttempt paymobOrderId(String paymobOrderId) {
        this.setPaymobOrderId(paymobOrderId);
        return this;
    }

    public void setPaymobOrderId(String paymobOrderId) {
        this.paymobOrderId = paymobOrderId;
    }

    public String getPaymobTransactionId() {
        return this.paymobTransactionId;
    }

    public PaymobAttempt paymobTransactionId(String paymobTransactionId) {
        this.setPaymobTransactionId(paymobTransactionId);
        return this;
    }

    public void setPaymobTransactionId(String paymobTransactionId) {
        this.paymobTransactionId = paymobTransactionId;
    }

    public Boolean getNeedsRefund() {
        return this.needsRefund;
    }

    public PaymobAttempt needsRefund(Boolean needsRefund) {
        this.setNeedsRefund(needsRefund);
        return this;
    }

    public void setNeedsRefund(Boolean needsRefund) {
        this.needsRefund = needsRefund;
    }

    public String getError() {
        return this.error;
    }

    public PaymobAttempt error(String error) {
        this.setError(error);
        return this;
    }

    public void setError(String error) {
        this.error = error;
    }

    public Instant getStartedAt() {
        return this.startedAt;
    }

    public PaymobAttempt startedAt(Instant startedAt) {
        this.setStartedAt(startedAt);
        return this;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public Instant getSettledAt() {
        return this.settledAt;
    }

    public PaymobAttempt settledAt(Instant settledAt) {
        this.setSettledAt(settledAt);
        return this;
    }

    public void setSettledAt(Instant settledAt) {
        this.settledAt = settledAt;
    }

    public Instant getReportedAt() {
        return this.reportedAt;
    }

    public PaymobAttempt reportedAt(Instant reportedAt) {
        this.setReportedAt(reportedAt);
        return this;
    }

    public void setReportedAt(Instant reportedAt) {
        this.reportedAt = reportedAt;
    }

    public ClinicSubscription getSubscription() {
        return this.subscription;
    }

    public void setSubscription(ClinicSubscription clinicSubscription) {
        this.subscription = clinicSubscription;
    }

    public PaymobAttempt subscription(ClinicSubscription clinicSubscription) {
        this.setSubscription(clinicSubscription);
        return this;
    }

    public SubscriptionInvoice getInvoice() {
        return this.invoice;
    }

    public void setInvoice(SubscriptionInvoice subscriptionInvoice) {
        this.invoice = subscriptionInvoice;
    }

    public PaymobAttempt invoice(SubscriptionInvoice subscriptionInvoice) {
        this.setInvoice(subscriptionInvoice);
        return this;
    }

    public SubscriptionCard getCard() {
        return this.card;
    }

    public void setCard(SubscriptionCard subscriptionCard) {
        this.card = subscriptionCard;
    }

    public PaymobAttempt card(SubscriptionCard subscriptionCard) {
        this.setCard(subscriptionCard);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PaymobAttempt)) {
            return false;
        }
        return getId() != null && getId().equals(((PaymobAttempt) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PaymobAttempt{" +
            "id=" + getId() +
            ", purpose='" + getPurpose() + "'" +
            ", status='" + getStatus() + "'" +
            ", amount=" + getAmount() +
            ", reference='" + getReference() + "'" +
            ", paymobIntentionId='" + getPaymobIntentionId() + "'" +
            ", paymobOrderId='" + getPaymobOrderId() + "'" +
            ", paymobTransactionId='" + getPaymobTransactionId() + "'" +
            ", needsRefund='" + getNeedsRefund() + "'" +
            ", error='" + getError() + "'" +
            ", startedAt='" + getStartedAt() + "'" +
            ", settledAt='" + getSettledAt() + "'" +
            ", reportedAt='" + getReportedAt() + "'" +
            "}";
    }
}
