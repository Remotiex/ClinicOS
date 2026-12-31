package com.remotiex.clinicos.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A clinic the feature is on for while its switch is CHOSEN.
 */
@Schema(description = "A clinic the feature is on for while its switch is CHOSEN.")
@Entity
@Table(name = "feature_switch_clinic")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class FeatureSwitchClinic implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(optional = false)
    @NotNull
    private FeatureSwitch featureSwitch;

    @ManyToOne(optional = false)
    @NotNull
    private Clinic clinic;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public FeatureSwitchClinic id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public FeatureSwitch getFeatureSwitch() {
        return this.featureSwitch;
    }

    public void setFeatureSwitch(FeatureSwitch featureSwitch) {
        this.featureSwitch = featureSwitch;
    }

    public FeatureSwitchClinic featureSwitch(FeatureSwitch featureSwitch) {
        this.setFeatureSwitch(featureSwitch);
        return this;
    }

    public Clinic getClinic() {
        return this.clinic;
    }

    public void setClinic(Clinic clinic) {
        this.clinic = clinic;
    }

    public FeatureSwitchClinic clinic(Clinic clinic) {
        this.setClinic(clinic);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof FeatureSwitchClinic)) {
            return false;
        }
        return getId() != null && getId().equals(((FeatureSwitchClinic) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "FeatureSwitchClinic{" +
            "id=" + getId() +
            "}";
    }
}
