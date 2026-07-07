package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.LedgerAccount;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the LedgerAccount entity.
 */
@Repository
public interface LedgerAccountRepository extends JpaRepository<LedgerAccount, Long> {
    default Optional<LedgerAccount> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<LedgerAccount> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<LedgerAccount> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select ledgerAccount from LedgerAccount ledgerAccount left join fetch ledgerAccount.clinic",
        countQuery = "select count(ledgerAccount) from LedgerAccount ledgerAccount"
    )
    Page<LedgerAccount> findAllWithToOneRelationships(Pageable pageable);

    @Query("select ledgerAccount from LedgerAccount ledgerAccount left join fetch ledgerAccount.clinic")
    List<LedgerAccount> findAllWithToOneRelationships();

    @Query("select ledgerAccount from LedgerAccount ledgerAccount left join fetch ledgerAccount.clinic where ledgerAccount.id =:id")
    Optional<LedgerAccount> findOneWithToOneRelationships(@Param("id") Long id);
}
