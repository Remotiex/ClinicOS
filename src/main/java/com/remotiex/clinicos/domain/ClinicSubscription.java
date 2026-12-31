package com.remotiex.clinicos.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
     * Before VAT, per billing interval. Empty until a package is chosen.
     */
    @Schema(description = "Before VAT, per billing interval. Empty until a package is chosen.")
    @DecimalMin(value = "0")
    @Column(name = "agreed_price", precision = 21, scale = 2)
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

    /**
     * Days from the end of the cover until the clinic is read-only.
     */
    @Schema(description = "Days from the end of the cover until the clinic is read-only.", required = true)
    @NotNull
    @Min(value = 0)
    @Max(value = 30)
    @Column(name = "grace_days", nullable = false)
    private Integer graceDays;

    @ManyToOne(optional = false)
    @NotNull
    private Clinic clinic;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "plan" }, allowSetters = true)
    private SubscriptionPlanVersion planVersion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "plan" }, allowSetters = true)
    private SubscriptionPlanVersion nextVersion;

    @ManyToOne(fetch = FetchType.LAZY)
    private SubscriptionPlan wantedPlan;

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

    public Integer getGraceDays() {
        return this.graceDays;
    }

    public ClinicSubscription graceDays(Integer graceDays) {
        this.setGraceDays(graceDays);
        return this;
    }

    public void setGraceDays(Integer graceDays) {
        this.graceDays = graceDays;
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

    public SubscriptionPlanVersion getPlanVersion() {
        return this.planVersion;
    }

    public void setPlanVersion(SubscriptionPlanVersion subscriptionPlanVersion) {
        this.planVersion = subscriptionPlanVersion;
    }

    public ClinicSubscription planVersion(SubscriptionPlanVersion subscriptionPlanVersion) {
        this.setPlanVersion(subscriptionPlanVersion);
        return this;
    }

    public SubscriptionPlanVersion getNextVersion() {
        return this.nextVersion;
    }

    public void setNextVersion(SubscriptionPlanVersion subscriptionPlanVersion) {
        this.nextVersion = subscriptionPlanVersion;
    }

    public ClinicSubscription nextVersion(SubscriptionPlanVersion subscriptionPlanVersion) {
        this.setNextVersion(subscriptionPlanVersion);
        return this;
    }

    public SubscriptionPlan getWantedPlan() {
        return this.wantedPlan;
    }

    public void setWantedPlan(SubscriptionPlan subscriptionPlan) {
        this.wantedPlan = subscriptionPlan;
    }

    public ClinicSubscription wantedPlan(SubscriptionPlan subscriptionPlan) {
        this.setWantedPlan(subscriptionPlan);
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
            ", graceDays=" + getGraceDays() +
            "}";
    }
}
