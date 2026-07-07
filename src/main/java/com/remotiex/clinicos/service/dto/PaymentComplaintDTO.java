package com.remotiex.clinicos.service.dto;

import com.remotiex.clinicos.domain.enumeration.ComplaintStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * A DTO for the {@link com.remotiex.clinicos.domain.PaymentComplaint} entity.
 */
@Schema(description = "FR-58: visible to OWNER role only — enforce in service layer.")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PaymentComplaintDTO implements Serializable {

    private Long id;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal claimedAmount;

    @Size(max = 500)
    private String note;

    @NotNull
    private ComplaintStatus status;

    @NotNull
    private ClinicDTO clinic;

    @NotNull
    private ReceiptDTO receipt;

    private UserProfileDTO resolvedBy;

    private LedgerTransactionDTO resolutionTransaction;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getClaimedAmount() {
        return claimedAmount;
    }

    public void setClaimedAmount(BigDecimal claimedAmount) {
        this.claimedAmount = claimedAmount;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public ComplaintStatus getStatus() {
        return status;
    }

    public void setStatus(ComplaintStatus status) {
        this.status = status;
    }

    public ClinicDTO getClinic() {
        return clinic;
    }

    public void setClinic(ClinicDTO clinic) {
        this.clinic = clinic;
    }

    public ReceiptDTO getReceipt() {
        return receipt;
    }

    public void setReceipt(ReceiptDTO receipt) {
        this.receipt = receipt;
    }

    public UserProfileDTO getResolvedBy() {
        return resolvedBy;
    }

    public void setResolvedBy(UserProfileDTO resolvedBy) {
        this.resolvedBy = resolvedBy;
    }

    public LedgerTransactionDTO getResolutionTransaction() {
        return resolutionTransaction;
    }

    public void setResolutionTransaction(LedgerTransactionDTO resolutionTransaction) {
        this.resolutionTransaction = resolutionTransaction;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PaymentComplaintDTO)) {
            return false;
        }

        PaymentComplaintDTO paymentComplaintDTO = (PaymentComplaintDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, paymentComplaintDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PaymentComplaintDTO{" +
            "id=" + getId() +
            ", claimedAmount=" + getClaimedAmount() +
            ", note='" + getNote() + "'" +
            ", status='" + getStatus() + "'" +
            ", clinic=" + getClinic() +
            ", receipt=" + getReceipt() +
            ", resolvedBy=" + getResolvedBy() +
            ", resolutionTransaction=" + getResolutionTransaction() +
            "}";
    }
}
