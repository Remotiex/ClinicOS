package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.LedgerTransaction;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the LedgerTransaction entity.
 */
@SuppressWarnings("unused")
@Repository
public interface LedgerTransactionRepository extends JpaRepository<LedgerTransaction, Long>, JpaSpecificationExecutor<LedgerTransaction> {}
