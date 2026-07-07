package com.remotiex.clinicos.service.dto;

import com.remotiex.clinicos.domain.enumeration.PaymentMethod;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link com.remotiex.clinicos.domain.Payment} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PaymentDTO implements Serializable {

    private Long id;

    @NotNull
    private PaymentMethod method;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal amount;

    @Size(max = 500)
    private String screenshotUrl;

    private UUID clientId;

    @NotNull
    private ClinicDTO clinic;

    @NotNull
    private BookingDTO booking;

    private LedgerTransactionDTO transaction;

    private UserProfileDTO verifiedBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public void setMethod(PaymentMethod method) {
        this.method = method;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getScreenshotUrl() {
        return screenshotUrl;
    }

    public void setScreenshotUrl(String screenshotUrl) {
        this.screenshotUrl = screenshotUrl;
    }

    public UUID getClientId() {
        return clientId;
    }

    public void setClientId(UUID clientId) {
        this.clientId = clientId;
    }

    public ClinicDTO getClinic() {
        return clinic;
    }

    public void setClinic(ClinicDTO clinic) {
        this.clinic = clinic;
    }

    public BookingDTO getBooking() {
        return booking;
    }

    public void setBooking(BookingDTO booking) {
        this.booking = booking;
    }

    public LedgerTransactionDTO getTransaction() {
        return transaction;
    }

    public void setTransaction(LedgerTransactionDTO transaction) {
        this.transaction = transaction;
    }

    public UserProfileDTO getVerifiedBy() {
        return verifiedBy;
    }

    public void setVerifiedBy(UserProfileDTO verifiedBy) {
        this.verifiedBy = verifiedBy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PaymentDTO)) {
            return false;
        }

        PaymentDTO paymentDTO = (PaymentDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, paymentDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PaymentDTO{" +
            "id=" + getId() +
            ", method='" + getMethod() + "'" +
            ", amount=" + getAmount() +
            ", screenshotUrl='" + getScreenshotUrl() + "'" +
            ", clientId='" + getClientId() + "'" +
            ", clinic=" + getClinic() +
            ", booking=" + getBooking() +
            ", transaction=" + getTransaction() +
            ", verifiedBy=" + getVerifiedBy() +
            "}";
    }
}
