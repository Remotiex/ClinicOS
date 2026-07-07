package com.remotiex.clinicos.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.remotiex.clinicos.domain.enumeration.ServiceKind;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * Catalog item: كشف / استشارة / إجراء / فتح ملف. doctorMember null = clinic-level.
 */
@Entity
@Table(name = "service_item")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "serviceitem")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ServiceItem implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Long)
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "kind", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private ServiceKind kind;

    @NotNull
    @Size(max = 120)
    @Column(name = "name_ar", length = 120, nullable = false)
    @org.springframework.data.elasticsearch.annotations.MultiField(
        mainField = @org.springframework.data.elasticsearch.annotations.Field(
            type = org.springframework.data.elasticsearch.annotations.FieldType.Text
        ),
        otherFields = {
            @org.springframework.data.elasticsearch.annotations.InnerField(
                suffix = "keyword",
                type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword,
                ignoreAbove = 256
            ),
        }
    )
    private String nameAr;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "price", precision = 21, scale = 2, nullable = false)
    private BigDecimal price;

    @Min(value = 0)
    @Column(name = "followup_window_days")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Integer)
    private Integer followupWindowDays;

    @DecimalMin(value = "0")
    @Column(name = "followup_price", precision = 21, scale = 2)
    private BigDecimal followupPrice;

    @NotNull
    @Column(name = "active", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Boolean)
    private Boolean active;

    @ManyToOne(optional = false)
    @NotNull
    private Clinic clinic;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "clinic", "userProfile" }, allowSetters = true)
    private ClinicMember doctorMember;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ServiceItem id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ServiceKind getKind() {
        return this.kind;
    }

    public ServiceItem kind(ServiceKind kind) {
        this.setKind(kind);
        return this;
    }

    public void setKind(ServiceKind kind) {
        this.kind = kind;
    }

    public String getNameAr() {
        return this.nameAr;
    }

    public ServiceItem nameAr(String nameAr) {
        this.setNameAr(nameAr);
        return this;
    }

    public void setNameAr(String nameAr) {
        this.nameAr = nameAr;
    }

    public BigDecimal getPrice() {
        return this.price;
    }

    public ServiceItem price(BigDecimal price) {
        this.setPrice(price);
        return this;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getFollowupWindowDays() {
        return this.followupWindowDays;
    }

    public ServiceItem followupWindowDays(Integer followupWindowDays) {
        this.setFollowupWindowDays(followupWindowDays);
        return this;
    }

    public void setFollowupWindowDays(Integer followupWindowDays) {
        this.followupWindowDays = followupWindowDays;
    }

    public BigDecimal getFollowupPrice() {
        return this.followupPrice;
    }

    public ServiceItem followupPrice(BigDecimal followupPrice) {
        this.setFollowupPrice(followupPrice);
        return this;
    }

    public void setFollowupPrice(BigDecimal followupPrice) {
        this.followupPrice = followupPrice;
    }

    public Boolean getActive() {
        return this.active;
    }

    public ServiceItem active(Boolean active) {
        this.setActive(active);
        return this;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public Clinic getClinic() {
        return this.clinic;
    }

    public void setClinic(Clinic clinic) {
        this.clinic = clinic;
    }

    public ServiceItem clinic(Clinic clinic) {
        this.setClinic(clinic);
        return this;
    }

    public ClinicMember getDoctorMember() {
        return this.doctorMember;
    }

    public void setDoctorMember(ClinicMember clinicMember) {
        this.doctorMember = clinicMember;
    }

    public ServiceItem doctorMember(ClinicMember clinicMember) {
        this.setDoctorMember(clinicMember);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ServiceItem)) {
            return false;
        }
        return getId() != null && getId().equals(((ServiceItem) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ServiceItem{" +
            "id=" + getId() +
            ", kind='" + getKind() + "'" +
            ", nameAr='" + getNameAr() + "'" +
            ", price=" + getPrice() +
            ", followupWindowDays=" + getFollowupWindowDays() +
            ", followupPrice=" + getFollowupPrice() +
            ", active='" + getActive() + "'" +
            "}";
    }
}
