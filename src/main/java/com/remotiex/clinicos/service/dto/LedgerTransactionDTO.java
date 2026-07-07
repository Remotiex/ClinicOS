package com.remotiex.clinicos.service.dto;

import com.remotiex.clinicos.domain.enumeration.TransactionKind;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link com.remotiex.clinicos.domain.LedgerTransaction} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class LedgerTransactionDTO implements Serializable {

    private Long id;

    @NotNull
    private TransactionKind kind;

    @Size(max = 255)
    private String overrideReason;

    @NotNull
    private Instant at;

    private UUID clientId;

    @NotNull
    private ClinicDTO clinic;

    private BookingDTO booking;

    private ShiftInstanceDTO shiftInstance;

    private LedgerTransactionDTO reversesTransaction;

    private UserProfileDTO createdBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TransactionKind getKind() {
        return kind;
    }

    public void setKind(TransactionKind kind) {
        this.kind = kind;
    }

    public String getOverrideReason() {
        return overrideReason;
    }

    public void setOverrideReason(String overrideReason) {
        this.overrideReason = overrideReason;
    }

    public Instant getAt() {
        return at;
    }

    public void setAt(Instant at) {
        this.at = at;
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

    public ShiftInstanceDTO getShiftInstance() {
        return shiftInstance;
    }

    public void setShiftInstance(ShiftInstanceDTO shiftInstance) {
        this.shiftInstance = shiftInstance;
    }

    public LedgerTransactionDTO getReversesTransaction() {
        return reversesTransaction;
    }

    public void setReversesTransaction(LedgerTransactionDTO reversesTransaction) {
        this.reversesTransaction = reversesTransaction;
    }

    public UserProfileDTO getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UserProfileDTO createdBy) {
        this.createdBy = createdBy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LedgerTransactionDTO)) {
            return false;
        }

        LedgerTransactionDTO ledgerTransactionDTO = (LedgerTransactionDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, ledgerTransactionDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "LedgerTransactionDTO{" +
            "id=" + getId() +
            ", kind='" + getKind() + "'" +
            ", overrideReason='" + getOverrideReason() + "'" +
            ", at='" + getAt() + "'" +
            ", clientId='" + getClientId() + "'" +
            ", clinic=" + getClinic() +
            ", booking=" + getBooking() +
            ", shiftInstance=" + getShiftInstance() +
            ", reversesTransaction=" + getReversesTransaction() +
            ", createdBy=" + getCreatedBy() +
            "}";
    }
}
