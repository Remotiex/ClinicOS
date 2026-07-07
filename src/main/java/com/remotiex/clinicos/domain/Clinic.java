package com.remotiex.clinicos.domain;

import com.remotiex.clinicos.domain.enumeration.ConfirmationMode;
import com.remotiex.clinicos.domain.enumeration.FirstVisitFeeScope;
import com.remotiex.clinicos.domain.enumeration.QueuePolicy;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A Clinic.
 */
@Entity
@Table(name = "clinic")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "clinic")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Clinic implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Long)
    private Long id;

    @NotNull
    @Size(max = 120)
    @Column(name = "name", length = 120, nullable = false)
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
    private String name;

    @NotNull
    @Size(max = 60)
    @Column(name = "slug", length = 60, nullable = false, unique = true)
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
    private String slug;

    @Size(max = 80)
    @Column(name = "specialty", length = 80)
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
    private String specialty;

    @Size(max = 255)
    @Column(name = "address", length = 255)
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
    private String address;

    @Size(max = 20)
    @Column(name = "phone", length = 20)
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
    private String phone;

    @Size(max = 20)
    @Column(name = "whatsapp_number", length = 20)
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
    private String whatsappNumber;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "confirmation_mode", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private ConfirmationMode confirmationMode;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "queue_policy", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private QueuePolicy queuePolicy;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "first_visit_fee_scope", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private FirstVisitFeeScope firstVisitFeeScope;

    @Min(value = 5)
    @Column(name = "pending_ttl_minutes")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Integer)
    private Integer pendingTtlMinutes;

    @Min(value = 0)
    @Column(name = "no_show_auto_hours")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Integer)
    private Integer noShowAutoHours;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Clinic id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public Clinic name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSlug() {
        return this.slug;
    }

    public Clinic slug(String slug) {
        this.setSlug(slug);
        return this;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getSpecialty() {
        return this.specialty;
    }

    public Clinic specialty(String specialty) {
        this.setSpecialty(specialty);
        return this;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public String getAddress() {
        return this.address;
    }

    public Clinic address(String address) {
        this.setAddress(address);
        return this;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return this.phone;
    }

    public Clinic phone(String phone) {
        this.setPhone(phone);
        return this;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getWhatsappNumber() {
        return this.whatsappNumber;
    }

    public Clinic whatsappNumber(String whatsappNumber) {
        this.setWhatsappNumber(whatsappNumber);
        return this;
    }

    public void setWhatsappNumber(String whatsappNumber) {
        this.whatsappNumber = whatsappNumber;
    }

    public ConfirmationMode getConfirmationMode() {
        return this.confirmationMode;
    }

    public Clinic confirmationMode(ConfirmationMode confirmationMode) {
        this.setConfirmationMode(confirmationMode);
        return this;
    }

    public void setConfirmationMode(ConfirmationMode confirmationMode) {
        this.confirmationMode = confirmationMode;
    }

    public QueuePolicy getQueuePolicy() {
        return this.queuePolicy;
    }

    public Clinic queuePolicy(QueuePolicy queuePolicy) {
        this.setQueuePolicy(queuePolicy);
        return this;
    }

    public void setQueuePolicy(QueuePolicy queuePolicy) {
        this.queuePolicy = queuePolicy;
    }

    public FirstVisitFeeScope getFirstVisitFeeScope() {
        return this.firstVisitFeeScope;
    }

    public Clinic firstVisitFeeScope(FirstVisitFeeScope firstVisitFeeScope) {
        this.setFirstVisitFeeScope(firstVisitFeeScope);
        return this;
    }

    public void setFirstVisitFeeScope(FirstVisitFeeScope firstVisitFeeScope) {
        this.firstVisitFeeScope = firstVisitFeeScope;
    }

    public Integer getPendingTtlMinutes() {
        return this.pendingTtlMinutes;
    }

    public Clinic pendingTtlMinutes(Integer pendingTtlMinutes) {
        this.setPendingTtlMinutes(pendingTtlMinutes);
        return this;
    }

    public void setPendingTtlMinutes(Integer pendingTtlMinutes) {
        this.pendingTtlMinutes = pendingTtlMinutes;
    }

    public Integer getNoShowAutoHours() {
        return this.noShowAutoHours;
    }

    public Clinic noShowAutoHours(Integer noShowAutoHours) {
        this.setNoShowAutoHours(noShowAutoHours);
        return this;
    }

    public void setNoShowAutoHours(Integer noShowAutoHours) {
        this.noShowAutoHours = noShowAutoHours;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Clinic)) {
            return false;
        }
        return getId() != null && getId().equals(((Clinic) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Clinic{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", slug='" + getSlug() + "'" +
            ", specialty='" + getSpecialty() + "'" +
            ", address='" + getAddress() + "'" +
            ", phone='" + getPhone() + "'" +
            ", whatsappNumber='" + getWhatsappNumber() + "'" +
            ", confirmationMode='" + getConfirmationMode() + "'" +
            ", queuePolicy='" + getQueuePolicy() + "'" +
            ", firstVisitFeeScope='" + getFirstVisitFeeScope() + "'" +
            ", pendingTtlMinutes=" + getPendingTtlMinutes() +
            ", noShowAutoHours=" + getNoShowAutoHours() +
            "}";
    }
}
