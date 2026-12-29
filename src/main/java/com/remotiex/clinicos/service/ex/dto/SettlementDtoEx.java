package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.TransactionKind;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * The settlement number, and everything behind it (FR-21 + FR-46 dispute pack).
 *
 * <p>{@code net} is the sum of the doctor's DOCTOR_PAYABLE entries in the period. The SIGN is the
 * direction (FR-53 bidirectional rent): negative ⇒ the clinic owes the doctor; positive ⇒ the doctor
 * owes the clinic. {@code direction} spells that out so the FE never has to guess.
 */
public record SettlementDtoEx(
    Long doctorMemberId,
    String doctorName,
    LocalDate from,
    LocalDate to,
    BigDecimal net,
    String direction,
    BigDecimal amountOwed,
    List<KindTotalDtoEx> byKind,
    List<SettlementEntryDtoEx> entries,
    /** Salary and hybrid doctors: the last months' pay, newest first, whatever the period above. */
    List<SalaryMonthDtoEx> salaryMonths
) {
    /** @param status whether payouts have covered this month, counting the oldest debt as paid first */
    public record SalaryMonthDtoEx(YearMonth month, BigDecimal amount, SalaryStatusEx status) {}

    public enum SalaryStatusEx {
        PAID,
        PARTLY_PAID,
        PENDING,
    }

    public record KindTotalDtoEx(TransactionKind kind, BigDecimal total) {}

    /** One contributing ledger entry — the dispute pack line. */
    public record SettlementEntryDtoEx(
        Long entryId,
        Long transactionId,
        TransactionKind kind,
        BigDecimal amount,
        String memo,
        Instant at,
        Long bookingId
    ) {}
}
