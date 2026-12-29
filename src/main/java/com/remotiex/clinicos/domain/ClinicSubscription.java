package com.remotiex.clinicos.domain;

import com.remotiex.clinicos.domain.enumeration.SubscriptionStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * One per clinic.
 */
@Schema(description = "One per clinic.")
@Entity
@Table(name = "clinic_subscription")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ClinicSubscription implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private SubscriptionStatus status;

    /**
     * Before VAT, per billing interval. Later changes to the plan's price don't change it.
     */
    @Schema(description = "Before VAT, per billing interval. Later changes to the plan's price don't change it.", required = true)
    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "agreed_price", precision = 21, scale = 2, nullable = false)
    private BigDecimal agreedPrice;

    /**
     * The first day that is not covered by the trial, a payment or a free period.
     */
    @Schema(description = "The first day that is not covered by the trial, a payment or a free period.", required = true)
    @NotNull
    @Column(name = "covered_until", nullable = false)
    private LocalDate coveredUntil;

    /**
     * Day of the month that periods start on. Kept so that 31 January leads to 28 February, then 31 March.
     */
    @Schema(
        description = "Day of the month that periods start on. Kept so that 31 January leads to 28 February, then 31 March.",
        required = true
    )
    @NotNull
    @Min(value = 1)
    @Max(value = 31)
    @Column(name = "billing_day", nullable = false)
    private Integer billingDay;

    @Column(name = "next_plan_from")
    private LocalDate nextPlanFrom;

    @NotNull
    @Column(name = "cancel_at_period_end", nullable = false)
    private Boolean cancelAtPeriodEnd;

    /**
     * What the clinic pays us a year at its agreed price, before VAT. Zero before its first payment and once it is lost.
     */
    @Schema(
        description = "What the clinic pays us a year at its agreed price, before VAT. Zero before its first payment and once it is lost.",
        required = true
    )
    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "annual_revenue", precision = 21, scale = 2, nullable = false)
    private BigDecimal annualRevenue;

    @ManyToOne(optional = false)
    @NotNull
    private Clinic clinic;

    @ManyToOne(optional = false)
    @NotNull
    private SubscriptionPlan plan;

    @ManyToOne(fetch = FetchType.LAZY)
    private SubscriptionPlan nextPlan;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ClinicSubscription id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public SubscriptionStatus getStatus() {
        return this.status;
    }

    public ClinicSubscription status(SubscriptionStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(SubscriptionStatus status) {
        this.status = status;
    }

    public BigDecimal getAgreedPrice() {
        return this.agreedPrice;
    }

    public ClinicSubscription agreedPrice(BigDecimal agreedPrice) {
        this.setAgreedPrice(agreedPrice);
        return this;
    }

    public void setAgreedPrice(BigDecimal agreedPrice) {
        this.agreedPrice = agreedPrice;
    }

    public LocalDate getCoveredUntil() {
        return this.coveredUntil;
    }

    public ClinicSubscription coveredUntil(LocalDate coveredUntil) {
        this.setCoveredUntil(coveredUntil);
        return this;
    }

    public void setCoveredUntil(LocalDate coveredUntil) {
        this.coveredUntil = coveredUntil;
    }

    public Integer getBillingDay() {
        return this.billingDay;
    }

    public ClinicSubscription billingDay(Integer billingDay) {
        this.setBillingDay(billingDay);
        return this;
    }

    public void setBillingDay(Integer billingDay) {
        this.billingDay = billingDay;
    }

    public LocalDate getNextPlanFrom() {
        return this.nextPlanFrom;
    }

    public ClinicSubscription nextPlanFrom(LocalDate nextPlanFrom) {
        this.setNextPlanFrom(nextPlanFrom);
        return this;
    }

    public void setNextPlanFrom(LocalDate nextPlanFrom) {
        this.nextPlanFrom = nextPlanFrom;
    }

    public Boolean getCancelAtPeriodEnd() {
        return this.cancelAtPeriodEnd;
    }

    public ClinicSubscription cancelAtPeriodEnd(Boolean cancelAtPeriodEnd) {
        this.setCancelAtPeriodEnd(cancelAtPeriodEnd);
        return this;
    }

    public void setCancelAtPeriodEnd(Boolean cancelAtPeriodEnd) {
        this.cancelAtPeriodEnd = cancelAtPeriodEnd;
    }

    public BigDecimal getAnnualRevenue() {
        return this.annualRevenue;
    }

    public ClinicSubscription annualRevenue(BigDecimal annualRevenue) {
        this.setAnnualRevenue(annualRevenue);
        return this;
    }

    public void setAnnualRevenue(BigDecimal annualRevenue) {
        this.annualRevenue = annualRevenue;
    }

    public Clinic getClinic() {
        return this.clinic;
    }

    public void setClinic(Clinic clinic) {
        this.clinic = clinic;
    }

    public ClinicSubscription clinic(Clinic clinic) {
        this.setClinic(clinic);
        return this;
    }

    public SubscriptionPlan getPlan() {
        return this.plan;
    }

    public void setPlan(SubscriptionPlan subscriptionPlan) {
        this.plan = subscriptionPlan;
    }

    public ClinicSubscription plan(SubscriptionPlan subscriptionPlan) {
        this.setPlan(subscriptionPlan);
        return this;
    }

    public SubscriptionPlan getNextPlan() {
        return this.nextPlan;
    }

    public void setNextPlan(SubscriptionPlan subscriptionPlan) {
        this.nextPlan = subscriptionPlan;
    }

    public ClinicSubscription nextPlan(SubscriptionPlan subscriptionPlan) {
        this.setNextPlan(subscriptionPlan);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ClinicSubscription)) {
            return false;
        }
        return getId() != null && getId().equals(((ClinicSubscription) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ClinicSubscription{" +
            "id=" + getId() +
            ", status='" + getStatus() + "'" +
            ", agreedPrice=" + getAgreedPrice() +
            ", coveredUntil='" + getCoveredUntil() + "'" +
            ", billingDay=" + getBillingDay() +
            ", nextPlanFrom='" + getNextPlanFrom() + "'" +
            ", cancelAtPeriodEnd='" + getCancelAtPeriodEnd() + "'" +
            ", annualRevenue=" + getAnnualRevenue() +
            "}";
    }
}
