package com.remotiex.clinicos.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.remotiex.clinicos.domain.enumeration.ReceiptDelivery;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * FR-56/59: versioned, numbered, system-sent (never tap-to-send).
 */
@Entity
@Table(name = "receipt")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "receipt")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Receipt implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Long)
    private Long id;

    @NotNull
    @Column(name = "receipt_no", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Long)
    private Long receiptNo;

    @NotNull
    @Min(value = 1)
    @Column(name = "version", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Integer)
    private Integer version;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "amount", precision = 21, scale = 2, nullable = false)
    private BigDecimal amount;

    @Lob
    @Column(name = "lines_json")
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
    private String linesJson;

    @NotNull
    @Size(max = 64)
    @Column(name = "public_token", length = 64, nullable = false, unique = true)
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
    private String publicToken;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "delivery", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private ReceiptDelivery delivery;

    @Column(name = "delivered_at")
    @org.springframework.data.elasticsearch.annotations.Field(
        type = org.springframework.data.elasticsearch.annotations.FieldType.Date,
        format = org.springframework.data.elasticsearch.annotations.DateFormat.date_time
    )
    private Instant deliveredAt;

    @ManyToOne(optional = false)
    @NotNull
    private Clinic clinic;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "clinic", "booking", "transaction", "verifiedBy" }, allowSetters = true)
    private Payment payment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "clinic", "payment", "supersedesReceipt", "message" }, allowSetters = true)
    private Receipt supersedesReceipt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "clinic", "booking" }, allowSetters = true)
    private ClinicMessage message;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Receipt id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getReceiptNo() {
        return this.receiptNo;
    }

    public Receipt receiptNo(Long receiptNo) {
        this.setReceiptNo(receiptNo);
        return this;
    }

    public void setReceiptNo(Long receiptNo) {
        this.receiptNo = receiptNo;
    }

    public Integer getVersion() {
        return this.version;
    }

    public Receipt version(Integer version) {
        this.setVersion(version);
        return this;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public BigDecimal getAmount() {
        return this.amount;
    }

    public Receipt amount(BigDecimal amount) {
        this.setAmount(amount);
        return this;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getLinesJson() {
        return this.linesJson;
    }

    public Receipt linesJson(String linesJson) {
        this.setLinesJson(linesJson);
        return this;
    }

    public void setLinesJson(String linesJson) {
        this.linesJson = linesJson;
    }

    public String getPublicToken() {
        return this.publicToken;
    }

    public Receipt publicToken(String publicToken) {
        this.setPublicToken(publicToken);
        return this;
    }

    public void setPublicToken(String publicToken) {
        this.publicToken = publicToken;
    }

    public ReceiptDelivery getDelivery() {
        return this.delivery;
    }

    public Receipt delivery(ReceiptDelivery delivery) {
        this.setDelivery(delivery);
        return this;
    }

    public void setDelivery(ReceiptDelivery delivery) {
        this.delivery = delivery;
    }

    public Instant getDeliveredAt() {
        return this.deliveredAt;
    }

    public Receipt deliveredAt(Instant deliveredAt) {
        this.setDeliveredAt(deliveredAt);
        return this;
    }

    public void setDeliveredAt(Instant deliveredAt) {
        this.deliveredAt = deliveredAt;
    }

    public Clinic getClinic() {
        return this.clinic;
    }

    public void setClinic(Clinic clinic) {
        this.clinic = clinic;
    }

    public Receipt clinic(Clinic clinic) {
        this.setClinic(clinic);
        return this;
    }

    public Payment getPayment() {
        return this.payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public Receipt payment(Payment payment) {
        this.setPayment(payment);
        return this;
    }

    public Receipt getSupersedesReceipt() {
        return this.supersedesReceipt;
    }

    public void setSupersedesReceipt(Receipt receipt) {
        this.supersedesReceipt = receipt;
    }

    public Receipt supersedesReceipt(Receipt receipt) {
        this.setSupersedesReceipt(receipt);
        return this;
    }

    public ClinicMessage getMessage() {
        return this.message;
    }

    public void setMessage(ClinicMessage clinicMessage) {
        this.message = clinicMessage;
    }

    public Receipt message(ClinicMessage clinicMessage) {
        this.setMessage(clinicMessage);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Receipt)) {
            return false;
        }
        return getId() != null && getId().equals(((Receipt) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Receipt{" +
            "id=" + getId() +
            ", receiptNo=" + getReceiptNo() +
            ", version=" + getVersion() +
            ", amount=" + getAmount() +
            ", linesJson='" + getLinesJson() + "'" +
            ", publicToken='" + getPublicToken() + "'" +
            ", delivery='" + getDelivery() + "'" +
            ", deliveredAt='" + getDeliveredAt() + "'" +
            "}";
    }
}
