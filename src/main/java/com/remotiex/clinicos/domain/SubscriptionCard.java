package com.remotiex.clinicos.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A card the owner saved at Paymob for renewals.
 */
@Schema(description = "A card the owner saved at Paymob for renewals.")
@Entity
@Table(name = "subscription_card")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SubscriptionCard implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * Paymob's card token, encrypted.
     */
    @Schema(description = "Paymob's card token, encrypted.", required = true)
    @NotNull
    @Size(max = 500)
    @Column(name = "token_cipher", length = 500, nullable = false)
    private String tokenCipher;

    @NotNull
    @Size(max = 4)
    @Column(name = "last_four", length = 4, nullable = false)
    private String lastFour;

    @Size(max = 30)
    @Column(name = "brand", length = 30)
    private String brand;

    @NotNull
    @Column(name = "is_default", nullable = false)
    private Boolean isDefault;

    @NotNull
    @Column(name = "added_at", nullable = false)
    private Instant addedAt;

    @Column(name = "removed_at")
    private Instant removedAt;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "clinic", "planVersion", "nextVersion", "wantedPlan" }, allowSetters = true)
    private ClinicSubscription subscription;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public SubscriptionCard id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTokenCipher() {
        return this.tokenCipher;
    }

    public SubscriptionCard tokenCipher(String tokenCipher) {
        this.setTokenCipher(tokenCipher);
        return this;
    }

    public void setTokenCipher(String tokenCipher) {
        this.tokenCipher = tokenCipher;
    }

    public String getLastFour() {
        return this.lastFour;
    }

    public SubscriptionCard lastFour(String lastFour) {
        this.setLastFour(lastFour);
        return this;
    }

    public void setLastFour(String lastFour) {
        this.lastFour = lastFour;
    }

    public String getBrand() {
        return this.brand;
    }

    public SubscriptionCard brand(String brand) {
        this.setBrand(brand);
        return this;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public Boolean getIsDefault() {
        return this.isDefault;
    }

    public SubscriptionCard isDefault(Boolean isDefault) {
        this.setIsDefault(isDefault);
        return this;
    }

    public void setIsDefault(Boolean isDefault) {
        this.isDefault = isDefault;
    }

    public Instant getAddedAt() {
        return this.addedAt;
    }

    public SubscriptionCard addedAt(Instant addedAt) {
        this.setAddedAt(addedAt);
        return this;
    }

    public void setAddedAt(Instant addedAt) {
        this.addedAt = addedAt;
    }

    public Instant getRemovedAt() {
        return this.removedAt;
    }

    public SubscriptionCard removedAt(Instant removedAt) {
        this.setRemovedAt(removedAt);
        return this;
    }

    public void setRemovedAt(Instant removedAt) {
        this.removedAt = removedAt;
    }

    public ClinicSubscription getSubscription() {
        return this.subscription;
    }

    public void setSubscription(ClinicSubscription clinicSubscription) {
        this.subscription = clinicSubscription;
    }

    public SubscriptionCard subscription(ClinicSubscription clinicSubscription) {
        this.setSubscription(clinicSubscription);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SubscriptionCard)) {
            return false;
        }
        return getId() != null && getId().equals(((SubscriptionCard) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SubscriptionCard{" +
            "id=" + getId() +
            ", tokenCipher='" + getTokenCipher() + "'" +
            ", lastFour='" + getLastFour() + "'" +
            ", brand='" + getBrand() + "'" +
            ", isDefault='" + getIsDefault() + "'" +
            ", addedAt='" + getAddedAt() + "'" +
            ", removedAt='" + getRemovedAt() + "'" +
            "}";
    }
}
