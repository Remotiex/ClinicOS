package com.remotiex.clinicos.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * One row, for all of ClinicOS.
 */
@Schema(description = "One row, for all of ClinicOS.")
@Entity
@Table(name = "subscription_settings")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SubscriptionSettings implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Min(value = 1)
    @Max(value = 90)
    @Column(name = "trial_days", nullable = false)
    private Integer trialDays;

    /**
     * From the end of the cover until the clinic is read-only.
     */
    @Schema(description = "From the end of the cover until the clinic is read-only.", required = true)
    @NotNull
    @Min(value = 0)
    @Max(value = 30)
    @Column(name = "grace_days", nullable = false)
    private Integer graceDays;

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

    public SubscriptionSettings id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getTrialDays() {
        return this.trialDays;
    }

    public SubscriptionSettings trialDays(Integer trialDays) {
        this.setTrialDays(trialDays);
        return this;
    }

    public void setTrialDays(Integer trialDays) {
        this.trialDays = trialDays;
    }

    public Integer getGraceDays() {
        return this.graceDays;
    }

    public SubscriptionSettings graceDays(Integer graceDays) {
        this.setGraceDays(graceDays);
        return this;
    }

    public void setGraceDays(Integer graceDays) {
        this.graceDays = graceDays;
    }

    public Instant getUpdatedAt() {
        return this.updatedAt;
    }

    public SubscriptionSettings updatedAt(Instant updatedAt) {
        this.setUpdatedAt(updatedAt);
        return this;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getUpdatedBy() {
        return this.updatedBy;
    }

    public SubscriptionSettings updatedBy(String updatedBy) {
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
        if (!(o instanceof SubscriptionSettings)) {
            return false;
        }
        return getId() != null && getId().equals(((SubscriptionSettings) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SubscriptionSettings{" +
            "id=" + getId() +
            ", trialDays=" + getTrialDays() +
            ", graceDays=" + getGraceDays() +
            ", updatedAt='" + getUpdatedAt() + "'" +
            ", updatedBy='" + getUpdatedBy() + "'" +
            "}";
    }
}
