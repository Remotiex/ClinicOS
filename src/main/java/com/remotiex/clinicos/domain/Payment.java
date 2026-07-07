package com.remotiex.clinicos.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.remotiex.clinicos.domain.enumeration.PaymentMethod;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.UUID;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * A Payment.
 */
@Entity
@Table(name = "payment")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "payment")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Payment implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Long)
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "method", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private PaymentMethod method;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "amount", precision = 21, scale = 2, nullable = false)
    private BigDecimal amount;

    @Size(max = 500)
    @Column(name = "screenshot_url", length = 500)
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
    private String screenshotUrl;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "client_id", length = 36, unique = true)
    private UUID clientId;

    @ManyToOne(optional = false)
    @NotNull
    private Clinic clinic;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(
        value = { "clinic", "shiftInstance", "profile", "account", "visitTypeService", "parentBooking", "policyVersion" },
        allowSetters = true
    )
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "clinic", "booking", "shiftInstance", "reversesTransaction", "createdBy" }, allowSetters = true)
    private LedgerTransaction transaction;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "internalUser" }, allowSetters = true)
    private UserProfile verifiedBy;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Payment id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public PaymentMethod getMethod() {
        return this.method;
    }

    public Payment method(PaymentMethod method) {
        this.setMethod(method);
        return this;
    }

    public void setMethod(PaymentMethod method) {
        this.method = method;
    }

    public BigDecimal getAmount() {
        return this.amount;
    }

    public Payment amount(BigDecimal amount) {
        this.setAmount(amount);
        return this;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getScreenshotUrl() {
        return this.screenshotUrl;
    }

    public Payment screenshotUrl(String screenshotUrl) {
        this.setScreenshotUrl(screenshotUrl);
        return this;
    }

    public void setScreenshotUrl(String screenshotUrl) {
        this.screenshotUrl = screenshotUrl;
    }

    public UUID getClientId() {
        return this.clientId;
    }

    public Payment clientId(UUID clientId) {
        this.setClientId(clientId);
        return this;
    }

    public void setClientId(UUID clientId) {
        this.clientId = clientId;
    }

    public Clinic getClinic() {
        return this.clinic;
    }

    public void setClinic(Clinic clinic) {
        this.clinic = clinic;
    }

    public Payment clinic(Clinic clinic) {
        this.setClinic(clinic);
        return this;
    }

    public Booking getBooking() {
        return this.booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public Payment booking(Booking booking) {
        this.setBooking(booking);
        return this;
    }

    public LedgerTransaction getTransaction() {
        return this.transaction;
    }

    public void setTransaction(LedgerTransaction ledgerTransaction) {
        this.transaction = ledgerTransaction;
    }

    public Payment transaction(LedgerTransaction ledgerTransaction) {
        this.setTransaction(ledgerTransaction);
        return this;
    }

    public UserProfile getVerifiedBy() {
        return this.verifiedBy;
    }

    public void setVerifiedBy(UserProfile userProfile) {
        this.verifiedBy = userProfile;
    }

    public Payment verifiedBy(UserProfile userProfile) {
        this.setVerifiedBy(userProfile);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Payment)) {
            return false;
        }
        return getId() != null && getId().equals(((Payment) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Payment{" +
            "id=" + getId() +
            ", method='" + getMethod() + "'" +
            ", amount=" + getAmount() +
            ", screenshotUrl='" + getScreenshotUrl() + "'" +
            ", clientId='" + getClientId() + "'" +
            "}";
    }
}
