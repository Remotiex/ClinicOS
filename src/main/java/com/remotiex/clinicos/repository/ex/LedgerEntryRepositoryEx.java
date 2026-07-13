package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.LedgerEntry;
import com.remotiex.clinicos.domain.enumeration.LedgerAccountType;
import com.remotiex.clinicos.domain.enumeration.TransactionKind;
import java.math.BigDecimal;
import java.time.Instant;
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

    interface KindTotal {
        TransactionKind getKind();
        BigDecimal getTotal();
    }
}
