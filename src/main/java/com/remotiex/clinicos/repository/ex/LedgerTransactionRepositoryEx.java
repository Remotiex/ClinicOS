package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.LedgerTransaction;
import com.remotiex.clinicos.domain.enumeration.TransactionKind;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LedgerTransactionRepositoryEx extends JpaRepository<LedgerTransaction, Long> {
    Optional<LedgerTransaction> findOneByIdAndClinic_Id(Long id, Long clinicId);

    /** Has any money moved for this doctor's visits on or after a day? */
    boolean existsByShiftInstance_DoctorMember_IdAndShiftInstance_DateGreaterThanEqual(Long doctorMemberId, LocalDate date);

    boolean existsByShiftInstance_Id(Long shiftInstanceId);

    /** Offline idempotency for payments posted from the device. */
    Optional<LedgerTransaction> findOneByClientId(UUID clientId);

    /** Owner dashboard (F1: FR-51) — how many overrides happened this period. Count only: an override's
     *  ledger impact varies per entry/account, so a single summed "amount" would be a made-up number. */
    long countByClinic_IdAndKindAndAtGreaterThanEqualAndAtLessThan(Long clinicId, TransactionKind kind, Instant from, Instant to);
}
