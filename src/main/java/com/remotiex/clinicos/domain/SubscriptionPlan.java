package com.remotiex.clinicos.domain;

import com.remotiex.clinicos.domain.enumeration.BillingInterval;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * What a clinic can subscribe to. An empty limit means unlimited.
 */
@Schema(description = "What a clinic can subscribe to. An empty limit means unlimited.")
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

    @NotNull
    @Size(max = 80)
    @Column(name = "name_ar", length = 80, nullable = false)
    private String nameAr;

    @NotNull
    @Size(max = 80)
    @Column(name = "name_en", length = 80, nullable = false)
    private String nameEn;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "billing_interval", nullable = false)
    private BillingInterval billingInterval;

    /**
     * Before VAT.
     */
    @Schema(description = "Before VAT.", required = true)
    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "price", precision = 21, scale = 2, nullable = false)
    private BigDecimal price;

    @Min(value = 1)
    @Column(name = "max_doctors")
    private Integer maxDoctors;

    @Min(value = 0)
    @Column(name = "max_receptionists")
    private Integer maxReceptionists;

    /**
     * False for a plan the ClinicOS team made for one clinic.
     */
    @Schema(description = "False for a plan the ClinicOS team made for one clinic.", required = true)
    @NotNull
    @Column(name = "is_public", nullable = false)
    private Boolean isPublic;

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

    public String getNameAr() {
        return this.nameAr;
    }

    public SubscriptionPlan nameAr(String nameAr) {
        this.setNameAr(nameAr);
        return this;
    }

    public void setNameAr(String nameAr) {
        this.nameAr = nameAr;
    }

    public String getNameEn() {
        return this.nameEn;
    }

    public SubscriptionPlan nameEn(String nameEn) {
        this.setNameEn(nameEn);
        return this;
    }

    public void setNameEn(String nameEn) {
        this.nameEn = nameEn;
    }

    public BillingInterval getBillingInterval() {
        return this.billingInterval;
    }

    public SubscriptionPlan billingInterval(BillingInterval billingInterval) {
        this.setBillingInterval(billingInterval);
        return this;
    }

    public void setBillingInterval(BillingInterval billingInterval) {
        this.billingInterval = billingInterval;
    }

    public BigDecimal getPrice() {
        return this.price;
    }

    public SubscriptionPlan price(BigDecimal price) {
        this.setPrice(price);
        return this;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getMaxDoctors() {
        return this.maxDoctors;
    }

    public SubscriptionPlan maxDoctors(Integer maxDoctors) {
        this.setMaxDoctors(maxDoctors);
        return this;
    }

    public void setMaxDoctors(Integer maxDoctors) {
        this.maxDoctors = maxDoctors;
    }

    public Integer getMaxReceptionists() {
        return this.maxReceptionists;
    }

    public SubscriptionPlan maxReceptionists(Integer maxReceptionists) {
        this.setMaxReceptionists(maxReceptionists);
        return this;
    }

    public void setMaxReceptionists(Integer maxReceptionists) {
        this.maxReceptionists = maxReceptionists;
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
            ", nameAr='" + getNameAr() + "'" +
            ", nameEn='" + getNameEn() + "'" +
            ", billingInterval='" + getBillingInterval() + "'" +
            ", price=" + getPrice() +
            ", maxDoctors=" + getMaxDoctors() +
            ", maxReceptionists=" + getMaxReceptionists() +
            ", isPublic='" + getIsPublic() + "'" +
            "}";
    }
}
