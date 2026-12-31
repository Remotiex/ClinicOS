package com.remotiex.clinicos.domain;

import com.remotiex.clinicos.domain.enumeration.PlanFeature;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * An exception for one clinic. It counts instead of what the clinic's package says.
 */
@Schema(description = "An exception for one clinic. It counts instead of what the clinic's package says.")
@Entity
@Table(name = "entitlement_override")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class EntitlementOverride implements Serializable {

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

    @Min(value = 0)
    @Column(name = "maximum")
    private Integer maximum;

    /**
     * Empty for one without an end.
     */
    @Schema(description = "Empty for one without an end.")
    @Column(name = "last_day")
    private LocalDate lastDay;

    @NotNull
    @Size(max = 200)
    @Column(name = "reason", length = 200, nullable = false)
    private String reason;

    @NotNull
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @NotNull
    @Size(max = 50)
    @Column(name = "created_by", length = 50, nullable = false)
    private String createdBy;

    /**
     * Set when it was ended early or replaced.
     */
    @Schema(description = "Set when it was ended early or replaced.")
    @Column(name = "ended_at")
    private Instant endedAt;

    @ManyToOne(optional = false)
    @NotNull
    private Clinic clinic;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public EntitlementOverride id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public PlanFeature getFeature() {
        return this.feature;
    }

    public EntitlementOverride feature(PlanFeature feature) {
        this.setFeature(feature);
        return this;
    }

    public void setFeature(PlanFeature feature) {
        this.feature = feature;
    }

    public Boolean getEnabled() {
        return this.enabled;
    }

    public EntitlementOverride enabled(Boolean enabled) {
        this.setEnabled(enabled);
        return this;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public Integer getMaximum() {
        return this.maximum;
    }

    public EntitlementOverride maximum(Integer maximum) {
        this.setMaximum(maximum);
        return this;
    }

    public void setMaximum(Integer maximum) {
        this.maximum = maximum;
    }

    public LocalDate getLastDay() {
        return this.lastDay;
    }

    public EntitlementOverride lastDay(LocalDate lastDay) {
        this.setLastDay(lastDay);
        return this;
    }

    public void setLastDay(LocalDate lastDay) {
        this.lastDay = lastDay;
    }

    public String getReason() {
        return this.reason;
    }

    public EntitlementOverride reason(String reason) {
        this.setReason(reason);
        return this;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }

    public EntitlementOverride createdAt(Instant createdAt) {
        this.setCreatedAt(createdAt);
        return this;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public String getCreatedBy() {
        return this.createdBy;
    }

    public EntitlementOverride createdBy(String createdBy) {
        this.setCreatedBy(createdBy);
        return this;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public Instant getEndedAt() {
        return this.endedAt;
    }

    public EntitlementOverride endedAt(Instant endedAt) {
        this.setEndedAt(endedAt);
        return this;
    }

    public void setEndedAt(Instant endedAt) {
        this.endedAt = endedAt;
    }

    public Clinic getClinic() {
        return this.clinic;
    }

    public void setClinic(Clinic clinic) {
        this.clinic = clinic;
    }

    public EntitlementOverride clinic(Clinic clinic) {
        this.setClinic(clinic);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof EntitlementOverride)) {
            return false;
        }
        return getId() != null && getId().equals(((EntitlementOverride) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "EntitlementOverride{" +
            "id=" + getId() +
            ", feature='" + getFeature() + "'" +
            ", enabled='" + getEnabled() + "'" +
            ", maximum=" + getMaximum() +
            ", lastDay='" + getLastDay() + "'" +
            ", reason='" + getReason() + "'" +
            ", createdAt='" + getCreatedAt() + "'" +
            ", createdBy='" + getCreatedBy() + "'" +
            ", endedAt='" + getEndedAt() + "'" +
            "}";
    }
}
