package com.remotiex.clinicos.domain;

import com.remotiex.clinicos.domain.enumeration.PlanFeature;
import com.remotiex.clinicos.domain.enumeration.SwitchMode;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * Turns a feature off for a fault or a gradual start. Nothing to do with payment. No row means on.
 */
@Schema(description = "Turns a feature off for a fault or a gradual start. Nothing to do with payment. No row means on.")
@Entity
@Table(name = "feature_switch")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class FeatureSwitch implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "feature", nullable = false, unique = true)
    private PlanFeature feature;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "mode", nullable = false)
    private SwitchMode mode;

    @Size(max = 200)
    @Column(name = "reason", length = 200)
    private String reason;

    @NotNull
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @NotNull
    @Size(max = 50)
    @Column(name = "updated_by", length = 50, nullable = false)
    private String updatedBy;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public FeatureSwitch id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public PlanFeature getFeature() {
        return this.feature;
    }

    public FeatureSwitch feature(PlanFeature feature) {
        this.setFeature(feature);
        return this;
    }

    public void setFeature(PlanFeature feature) {
        this.feature = feature;
    }

    public SwitchMode getMode() {
        return this.mode;
    }

    public FeatureSwitch mode(SwitchMode mode) {
        this.setMode(mode);
        return this;
    }

    public void setMode(SwitchMode mode) {
        this.mode = mode;
    }

    public String getReason() {
        return this.reason;
    }

    public FeatureSwitch reason(String reason) {
        this.setReason(reason);
        return this;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Instant getUpdatedAt() {
        return this.updatedAt;
    }

    public FeatureSwitch updatedAt(Instant updatedAt) {
        this.setUpdatedAt(updatedAt);
        return this;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getUpdatedBy() {
        return this.updatedBy;
    }

    public FeatureSwitch updatedBy(String updatedBy) {
        this.setUpdatedBy(updatedBy);
        return this;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof FeatureSwitch)) {
            return false;
        }
        return getId() != null && getId().equals(((FeatureSwitch) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "FeatureSwitch{" +
            "id=" + getId() +
            ", feature='" + getFeature() + "'" +
            ", mode='" + getMode() + "'" +
            ", reason='" + getReason() + "'" +
            ", updatedAt='" + getUpdatedAt() + "'" +
            ", updatedBy='" + getUpdatedBy() + "'" +
            "}";
    }
}
