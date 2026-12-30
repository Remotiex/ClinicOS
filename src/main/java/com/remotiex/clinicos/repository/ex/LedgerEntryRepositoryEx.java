package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.LedgerEntry;
import com.remotiex.clinicos.domain.enumeration.LedgerAccountType;
import com.remotiex.clinicos.domain.enumeration.TransactionKind;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * The ledger is append-only truth: there are NO balance columns anywhere. Every balance, settlement
 * and day-close figure is a QUERY over these entries.
 */
@Repository
public interface LedgerEntryRepositoryEx extends JpaRepository<LedgerEntry, Long> {
    /** The lines of one posting — used to build its exact negation when reversing. */
    List<LedgerEntry> findByTransaction_Id(Long transactionId);

    /** Balance of one account = sum of its entries. */
    @Query("select coalesce(sum(e.amount), 0) from LedgerEntry e where e.clinic.id = :clinicId and e.account.id = :accountId")
    BigDecimal balanceOf(@Param("clinicId") Long clinicId, @Param("accountId") Long accountId);

    /** Balance of one account just before a moment. */
    @Query(
        "select coalesce(sum(e.amount), 0) from LedgerEntry e join e.transaction t " +
            "where e.clinic.id = :clinicId and e.account.id = :accountId and t.at < :before"
    )
    BigDecimal balanceBefore(@Param("clinicId") Long clinicId, @Param("accountId") Long accountId, @Param("before") Instant before);

    /** One visit's balance on accounts of a type, e.g. what the patient still owes for it (PATIENT_CREDIT). */
    @Query(
        "select coalesce(sum(e.amount), 0) from LedgerEntry e join e.transaction t join e.account a " +
            "where e.clinic.id = :clinicId and t.booking.id = :bookingId and a.type = :type"
    )
    BigDecimal balanceForBooking(
        @Param("clinicId") Long clinicId,
        @Param("bookingId") Long bookingId,
        @Param("type") LedgerAccountType type
    );

    /** Settlement report: entries on a doctor's payable account over a period, newest last. */
    @EntityGraph(attributePaths = { "transaction" })
    @Query(
        "select e from LedgerEntry e join e.transaction t " +
            "where e.clinic.id = :clinicId and e.account.id = :accountId and t.at >= :from and t.at < :to " +
            "order by t.at asc"
    )
    List<LedgerEntry> entriesInPeriod(
        @Param("clinicId") Long clinicId,
        @Param("accountId") Long accountId,
        @Param("from") Instant from,
        @Param("to") Instant to
    );

    /** Settlement summary: the same entries grouped by what caused them. */
    @Query(
        "select t.kind as kind, coalesce(sum(e.amount), 0) as total from LedgerEntry e join e.transaction t " +
            "where e.clinic.id = :clinicId and e.account.id = :accountId and t.at >= :from and t.at < :to " +
            "group by t.kind"
    )
    List<KindTotal> totalsByKindInPeriod(
        @Param("clinicId") Long clinicId,
        @Param("accountId") Long accountId,
        @Param("from") Instant from,
        @Param("to") Instant to
    );

    /** Day-close: cash movement across ALL clinic accounts of a type within a window. */
    @Query(
        "select coalesce(sum(e.amount), 0) from LedgerEntry e join e.transaction t join e.account a " +
            "where e.clinic.id = :clinicId and a.type = :type and t.at >= :from and t.at < :to"
    )
    BigDecimal movementOfTypeInPeriod(
        @Param("clinicId") Long clinicId,
        @Param("type") LedgerAccountType type,
        @Param("from") Instant from,
        @Param("to") Instant to
    );

    /** Money received in a window for one doctor's visits, by the day of the visit. {@code visitsTo} may be null. */
    @Query(
        "select coalesce(sum(e.amount), 0) from LedgerEntry e join e.transaction t join e.account a join t.shiftInstance s " +
            "where e.clinic.id = :clinicId and a.type in :types and s.doctorMember.id = :doctorId and t.at >= :from and t.at < :to " +
            "and s.date >= :visitsFrom and (:visitsTo is null or s.date <= :visitsTo)"
    )
    BigDecimal collectedForDoctor(
        @Param("clinicId") Long clinicId,
        @Param("doctorId") Long doctorId,
        @Param("types") List<LedgerAccountType> types,
        @Param("from") Instant from,
        @Param("to") Instant to,
        @Param("visitsFrom") LocalDate visitsFrom,
        @Param("visitsTo") LocalDate visitsTo
    );

    /** One kind of entry on an account, newest first. */
    @EntityGraph(attributePaths = "transaction")
    List<LedgerEntry> findByAccount_IdAndTransaction_KindOrderByTransaction_AtDescIdDesc(Long accountId, TransactionKind kind);

    interface KindTotal {
        TransactionKind getKind();
        BigDecimal getTotal();
    }

    /**
     * Owner dashboard (F1: FR-51) — per-doctor daily clinic share. CLINIC_REVENUE entries are negative
     * when the clinic earns (same convention as everywhere else); negate the totals in Java, not JPQL.
     */
    @Query(
        "select t.booking.shiftInstance.doctorMember.id as doctorMemberId, t.booking.shiftInstance.date as date, " +
            "coalesce(sum(e.amount), 0) as total from LedgerEntry e join e.transaction t join e.account a " +
            "where e.clinic.id = :clinicId and a.type = :type " +
            "and t.booking is not null and t.booking.shiftInstance.date between :from and :to " +
            "and t.booking.shiftInstance.doctorMember is not null " +
            "group by t.booking.shiftInstance.doctorMember.id, t.booking.shiftInstance.date"
    )
    List<DoctorDayTotal> clinicShareByDoctorAndDate(
        @Param("clinicId") Long clinicId,
        @Param("type") LedgerAccountType type,
        @Param("from") LocalDate from,
        @Param("to") LocalDate to
    );

    interface DoctorDayTotal {
        Long getDoctorMemberId();
        LocalDate getDate();
        BigDecimal getTotal();
    }
}
