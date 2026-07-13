package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.LedgerTransaction;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LedgerTransactionRepositoryEx extends JpaRepository<LedgerTransaction, Long> {
    Optional<LedgerTransaction> findOneByIdAndClinic_Id(Long id, Long clinicId);

    /** Offline idempotency for payments posted from the device. */
    Optional<LedgerTransaction> findOneByClientId(UUID clientId);
}
