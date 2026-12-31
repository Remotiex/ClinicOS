package com.remotiex.clinicos.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * What a clinic can subscribe to. What it costs and includes is in its versions.
 */
@Schema(description = "What a clinic can subscribe to. What it costs and includes is in its versions.")
@Entity
@Table(name = "subscription_plan")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SubscriptionPlan implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 40)
    @Column(name = "code", length = 40, nullable = false, unique = true)
    private String code;

    /**
     * False for a plan the ClinicOS team made for one clinic.
     */
    @Schema(description = "False for a plan the ClinicOS team made for one clinic.", required = true)
    @NotNull
    @Column(name = "is_public", nullable = false)
    private Boolean isPublic;

    /**
     * False once we stopped selling it. The clinics that have it keep it.
     */
    @Schema(description = "False once we stopped selling it. The clinics that have it keep it.", required = true)
    @NotNull
    @Column(name = "on_sale", nullable = false)
    private Boolean onSale;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public SubscriptionPlan id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return this.code;
    }

    public SubscriptionPlan code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Boolean getIsPublic() {
        return this.isPublic;
    }

    public SubscriptionPlan isPublic(Boolean isPublic) {
        this.setIsPublic(isPublic);
        return this;
    }

    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }

    public Boolean getOnSale() {
        return this.onSale;
    }

    public SubscriptionPlan onSale(Boolean onSale) {
        this.setOnSale(onSale);
        return this;
    }

    public void setOnSale(Boolean onSale) {
        this.onSale = onSale;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SubscriptionPlan)) {
            return false;
        }
        return getId() != null && getId().equals(((SubscriptionPlan) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SubscriptionPlan{" +
            "id=" + getId() +
            ", code='" + getCode() + "'" +
            ", isPublic='" + getIsPublic() + "'" +
            ", onSale='" + getOnSale() + "'" +
            "}";
    }
}
