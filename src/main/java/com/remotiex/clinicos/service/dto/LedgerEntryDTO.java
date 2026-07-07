package com.remotiex.clinicos.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * A DTO for the {@link com.remotiex.clinicos.domain.LedgerEntry} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class LedgerEntryDTO implements Serializable {

    private Long id;

    @NotNull
    private BigDecimal amount;

    @Size(max = 255)
    private String memo;

    @NotNull
    private ClinicDTO clinic;

    @NotNull
    private LedgerTransactionDTO transaction;

    @NotNull
    private LedgerAccountDTO account;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }

    public ClinicDTO getClinic() {
        return clinic;
    }

    public void setClinic(ClinicDTO clinic) {
        this.clinic = clinic;
    }

    public LedgerTransactionDTO getTransaction() {
        return transaction;
    }

    public void setTransaction(LedgerTransactionDTO transaction) {
        this.transaction = transaction;
    }

    public LedgerAccountDTO getAccount() {
        return account;
    }

    public void setAccount(LedgerAccountDTO account) {
        this.account = account;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LedgerEntryDTO)) {
            return false;
        }

        LedgerEntryDTO ledgerEntryDTO = (LedgerEntryDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, ledgerEntryDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "LedgerEntryDTO{" +
            "id=" + getId() +
            ", amount=" + getAmount() +
            ", memo='" + getMemo() + "'" +
            ", clinic=" + getClinic() +
            ", transaction=" + getTransaction() +
            ", account=" + getAccount() +
            "}";
    }
}
