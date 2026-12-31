package com.remotiex.clinicos.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.remotiex.clinicos.domain.enumeration.PlanFeature;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * What a version includes. A feature without a row is not included.
 */
@Schema(description = "What a version includes. A feature without a row is not included.")
@Entity
@Table(name = "plan_entitlement")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PlanEntitlement implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "feature", nullable = false)
    private PlanFeature feature;

    @NotNull
    @Column(name = "enabled", nullable = false)
    private Boolean enabled;

    /**
     * For a feature that is counted. Empty means no limit.
     */
    @Schema(description = "For a feature that is counted. Empty means no limit.")
    @Min(value = 0)
    @Column(name = "maximum")
    private Integer maximum;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "plan" }, allowSetters = true)
    private SubscriptionPlanVersion planVersion;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public PlanEntitlement id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public PlanFeature getFeature() {
        return this.feature;
    }

    public PlanEntitlement feature(PlanFeature feature) {
        this.setFeature(feature);
        return this;
    }

    public void setFeature(PlanFeature feature) {
        this.feature = feature;
    }

    public Boolean getEnabled() {
        return this.enabled;
    }

    public PlanEntitlement enabled(Boolean enabled) {
        this.setEnabled(enabled);
        return this;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public Integer getMaximum() {
        return this.maximum;
    }

    public PlanEntitlement maximum(Integer maximum) {
        this.setMaximum(maximum);
        return this;
    }

    public void setMaximum(Integer maximum) {
        this.maximum = maximum;
    }

    public SubscriptionPlanVersion getPlanVersion() {
        return this.planVersion;
    }

    public void setPlanVersion(SubscriptionPlanVersion subscriptionPlanVersion) {
        this.planVersion = subscriptionPlanVersion;
    }

    public PlanEntitlement planVersion(SubscriptionPlanVersion subscriptionPlanVersion) {
        this.setPlanVersion(subscriptionPlanVersion);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PlanEntitlement)) {
            return false;
        }
        return getId() != null && getId().equals(((PlanEntitlement) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PlanEntitlement{" +
            "id=" + getId() +
            ", feature='" + getFeature() + "'" +
            ", enabled='" + getEnabled() + "'" +
            ", maximum=" + getMaximum() +
            "}";
    }
}
