package com.remotiex.clinicos.domain;

import com.remotiex.clinicos.domain.enumeration.BillingInterval;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * Never edited once it has a first day on sale: a change is a new version.
 */
@Schema(description = "Never edited once it has a first day on sale: a change is a new version.")
@Entity
@Table(name = "subscription_plan_version")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SubscriptionPlanVersion implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Min(value = 1)
    @Column(name = "version_no", nullable = false)
    private Integer versionNo;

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

    /**
     * The first day new clinics get it. Empty for a draft.
     */
    @Schema(description = "The first day new clinics get it. Empty for a draft.")
    @Column(name = "on_sale_from")
    private LocalDate onSaleFrom;

    /**
     * How often it was saved, so that two people can't overwrite each other's draft.
     */
    @Schema(description = "How often it was saved, so that two people can't overwrite each other's draft.", required = true)
    @NotNull
    @Min(value = 1)
    @Column(name = "revision", nullable = false)
    private Integer revision;

    @NotNull
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @NotNull
    @Size(max = 50)
    @Column(name = "updated_by", length = 50, nullable = false)
    private String updatedBy;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Size(max = 50)
    @Column(name = "published_by", length = 50)
    private String publishedBy;

    @ManyToOne(optional = false)
    @NotNull
    private SubscriptionPlan plan;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public SubscriptionPlanVersion id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getVersionNo() {
        return this.versionNo;
    }

    public SubscriptionPlanVersion versionNo(Integer versionNo) {
        this.setVersionNo(versionNo);
        return this;
    }

    public void setVersionNo(Integer versionNo) {
        this.versionNo = versionNo;
    }

    public String getNameAr() {
        return this.nameAr;
    }

    public SubscriptionPlanVersion nameAr(String nameAr) {
        this.setNameAr(nameAr);
        return this;
    }

    public void setNameAr(String nameAr) {
        this.nameAr = nameAr;
    }

    public String getNameEn() {
        return this.nameEn;
    }

    public SubscriptionPlanVersion nameEn(String nameEn) {
        this.setNameEn(nameEn);
        return this;
    }

    public void setNameEn(String nameEn) {
        this.nameEn = nameEn;
    }

    public BillingInterval getBillingInterval() {
        return this.billingInterval;
    }

    public SubscriptionPlanVersion billingInterval(BillingInterval billingInterval) {
        this.setBillingInterval(billingInterval);
        return this;
    }

    public void setBillingInterval(BillingInterval billingInterval) {
        this.billingInterval = billingInterval;
    }

    public BigDecimal getPrice() {
        return this.price;
    }

    public SubscriptionPlanVersion price(BigDecimal price) {
        this.setPrice(price);
        return this;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public LocalDate getOnSaleFrom() {
        return this.onSaleFrom;
    }

    public SubscriptionPlanVersion onSaleFrom(LocalDate onSaleFrom) {
        this.setOnSaleFrom(onSaleFrom);
        return this;
    }

    public void setOnSaleFrom(LocalDate onSaleFrom) {
        this.onSaleFrom = onSaleFrom;
    }

    public Integer getRevision() {
        return this.revision;
    }

    public SubscriptionPlanVersion revision(Integer revision) {
        this.setRevision(revision);
        return this;
    }

    public void setRevision(Integer revision) {
        this.revision = revision;
    }

    public Instant getUpdatedAt() {
        return this.updatedAt;
    }

    public SubscriptionPlanVersion updatedAt(Instant updatedAt) {
        this.setUpdatedAt(updatedAt);
        return this;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getUpdatedBy() {
        return this.updatedBy;
    }

    public SubscriptionPlanVersion updatedBy(String updatedBy) {
        this.setUpdatedBy(updatedBy);
        return this;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public Instant getPublishedAt() {
        return this.publishedAt;
    }

    public SubscriptionPlanVersion publishedAt(Instant publishedAt) {
        this.setPublishedAt(publishedAt);
        return this;
    }

    public void setPublishedAt(Instant publishedAt) {
        this.publishedAt = publishedAt;
    }

    public String getPublishedBy() {
        return this.publishedBy;
    }

    public SubscriptionPlanVersion publishedBy(String publishedBy) {
        this.setPublishedBy(publishedBy);
        return this;
    }

    public void setPublishedBy(String publishedBy) {
        this.publishedBy = publishedBy;
    }

    public SubscriptionPlan getPlan() {
        return this.plan;
    }

    public void setPlan(SubscriptionPlan subscriptionPlan) {
        this.plan = subscriptionPlan;
    }

    public SubscriptionPlanVersion plan(SubscriptionPlan subscriptionPlan) {
        this.setPlan(subscriptionPlan);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SubscriptionPlanVersion)) {
            return false;
        }
        return getId() != null && getId().equals(((SubscriptionPlanVersion) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SubscriptionPlanVersion{" +
            "id=" + getId() +
            ", versionNo=" + getVersionNo() +
            ", nameAr='" + getNameAr() + "'" +
            ", nameEn='" + getNameEn() + "'" +
            ", billingInterval='" + getBillingInterval() + "'" +
            ", price=" + getPrice() +
            ", onSaleFrom='" + getOnSaleFrom() + "'" +
            ", revision=" + getRevision() +
            ", updatedAt='" + getUpdatedAt() + "'" +
            ", updatedBy='" + getUpdatedBy() + "'" +
            ", publishedAt='" + getPublishedAt() + "'" +
            ", publishedBy='" + getPublishedBy() + "'" +
            "}";
    }
}
