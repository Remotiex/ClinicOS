package com.remotiex.clinicos.service.dto;

import com.remotiex.clinicos.domain.enumeration.ReceiptDelivery;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.remotiex.clinicos.domain.Receipt} entity.
 */
@Schema(description = "FR-56/59: versioned, numbered, system-sent (never tap-to-send).")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ReceiptDTO implements Serializable {

    private Long id;

    @NotNull
    private Long receiptNo;

    @NotNull
    @Min(value = 1)
    private Integer version;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal amount;

    @Lob
    private String linesJson;

    @NotNull
    @Size(max = 64)
    private String publicToken;

    @NotNull
    private ReceiptDelivery delivery;

    private Instant deliveredAt;

    @NotNull
    private ClinicDTO clinic;

    @NotNull
    private PaymentDTO payment;

    private ReceiptDTO supersedesReceipt;

    private ClinicMessageDTO message;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getReceiptNo() {
        return receiptNo;
    }

    public void setReceiptNo(Long receiptNo) {
        this.receiptNo = receiptNo;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getLinesJson() {
        return linesJson;
    }

    public void setLinesJson(String linesJson) {
        this.linesJson = linesJson;
    }

    public String getPublicToken() {
        return publicToken;
    }

    public void setPublicToken(String publicToken) {
        this.publicToken = publicToken;
    }

    public ReceiptDelivery getDelivery() {
        return delivery;
    }

    public void setDelivery(ReceiptDelivery delivery) {
        this.delivery = delivery;
    }

    public Instant getDeliveredAt() {
        return deliveredAt;
    }

    public void setDeliveredAt(Instant deliveredAt) {
        this.deliveredAt = deliveredAt;
    }

    public ClinicDTO getClinic() {
        return clinic;
    }

    public void setClinic(ClinicDTO clinic) {
        this.clinic = clinic;
    }

    public PaymentDTO getPayment() {
        return payment;
    }

    public void setPayment(PaymentDTO payment) {
        this.payment = payment;
    }

    public ReceiptDTO getSupersedesReceipt() {
        return supersedesReceipt;
    }

    public void setSupersedesReceipt(ReceiptDTO supersedesReceipt) {
        this.supersedesReceipt = supersedesReceipt;
    }

    public ClinicMessageDTO getMessage() {
        return message;
    }

    public void setMessage(ClinicMessageDTO message) {
        this.message = message;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ReceiptDTO)) {
            return false;
        }

        ReceiptDTO receiptDTO = (ReceiptDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, receiptDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ReceiptDTO{" +
            "id=" + getId() +
            ", receiptNo=" + getReceiptNo() +
            ", version=" + getVersion() +
            ", amount=" + getAmount() +
            ", linesJson='" + getLinesJson() + "'" +
            ", publicToken='" + getPublicToken() + "'" +
            ", delivery='" + getDelivery() + "'" +
            ", deliveredAt='" + getDeliveredAt() + "'" +
            ", clinic=" + getClinic() +
            ", payment=" + getPayment() +
            ", supersedesReceipt=" + getSupersedesReceipt() +
            ", message=" + getMessage() +
            "}";
    }
}
