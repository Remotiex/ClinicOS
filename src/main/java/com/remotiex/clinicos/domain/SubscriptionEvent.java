package com.remotiex.clinicos.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.remotiex.clinicos.domain.enumeration.SubscriptionEventType;
import com.remotiex.clinicos.domain.enumeration.SubscriptionStatus;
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
 * Append-only history.
 */
@Schema(description = "Append-only history.")
@Entity
@Table(name = "subscription_event")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SubscriptionEvent implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private SubscriptionEventType type;

    /**
     * The subscription's status after the event.
     */
    @Schema(description = "The subscription's status after the event.", required = true)
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private SubscriptionStatus status;

    @Size(max = 255)
    @Column(name = "detail", length = 255)
    private String detail;

    @NotNull
    @Column(name = "at", nullable = false)
    private Instant at;

    @NotNull
    @Size(max = 50)
    @Column(name = "actor_login", length = 50, nullable = false)
    private String actorLogin;

    /**
     * The subscription's annual revenue after the event, so that past months can be worked out.
     */
    @Schema(description = "The subscription's annual revenue after the event, so that past months can be worked out.", required = true)
    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "annual_revenue", precision = 21, scale = 2, nullable = false)
    private BigDecimal annualRevenue;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "clinic", "planVersion", "nextVersion", "wantedPlan" }, allowSetters = true)
    private ClinicSubscription subscription;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "plan" }, allowSetters = true)
    private SubscriptionPlanVersion planVersion;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public SubscriptionEvent id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public SubscriptionEventType getType() {
        return this.type;
    }

    public SubscriptionEvent type(SubscriptionEventType type) {
        this.setType(type);
        return this;
    }

    public void setType(SubscriptionEventType type) {
        this.type = type;
    }

    public SubscriptionStatus getStatus() {
        return this.status;
    }

    public SubscriptionEvent status(SubscriptionStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(SubscriptionStatus status) {
        this.status = status;
    }

    public String getDetail() {
        return this.detail;
    }

    public SubscriptionEvent detail(String detail) {
        this.setDetail(detail);
        return this;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }

    public Instant getAt() {
        return this.at;
    }

    public SubscriptionEvent at(Instant at) {
        this.setAt(at);
        return this;
    }

    public void setAt(Instant at) {
        this.at = at;
    }

    public String getActorLogin() {
        return this.actorLogin;
    }

    public SubscriptionEvent actorLogin(String actorLogin) {
        this.setActorLogin(actorLogin);
        return this;
    }

    public void setActorLogin(String actorLogin) {
        this.actorLogin = actorLogin;
    }

    public BigDecimal getAnnualRevenue() {
        return this.annualRevenue;
    }

    public SubscriptionEvent annualRevenue(BigDecimal annualRevenue) {
        this.setAnnualRevenue(annualRevenue);
        return this;
    }

    public void setAnnualRevenue(BigDecimal annualRevenue) {
        this.annualRevenue = annualRevenue;
    }

    public ClinicSubscription getSubscription() {
        return this.subscription;
    }

    public void setSubscription(ClinicSubscription clinicSubscription) {
        this.subscription = clinicSubscription;
    }

    public SubscriptionEvent subscription(ClinicSubscription clinicSubscription) {
        this.setSubscription(clinicSubscription);
        return this;
    }

    public SubscriptionPlanVersion getPlanVersion() {
        return this.planVersion;
    }

    public void setPlanVersion(SubscriptionPlanVersion subscriptionPlanVersion) {
        this.planVersion = subscriptionPlanVersion;
    }

    public SubscriptionEvent planVersion(SubscriptionPlanVersion subscriptionPlanVersion) {
        this.setPlanVersion(subscriptionPlanVersion);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SubscriptionEvent)) {
            return false;
        }
        return getId() != null && getId().equals(((SubscriptionEvent) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SubscriptionEvent{" +
            "id=" + getId() +
            ", type='" + getType() + "'" +
            ", status='" + getStatus() + "'" +
            ", detail='" + getDetail() + "'" +
            ", at='" + getAt() + "'" +
            ", actorLogin='" + getActorLogin() + "'" +
            ", annualRevenue=" + getAnnualRevenue() +
            "}";
    }
}
