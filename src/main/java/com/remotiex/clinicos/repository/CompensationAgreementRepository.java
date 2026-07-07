package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.CompensationAgreement;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the CompensationAgreement entity.
 */
@Repository
public interface CompensationAgreementRepository extends JpaRepository<CompensationAgreement, Long> {
    default Optional<CompensationAgreement> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<CompensationAgreement> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<CompensationAgreement> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select compensationAgreement from CompensationAgreement compensationAgreement left join fetch compensationAgreement.clinic",
        countQuery = "select count(compensationAgreement) from CompensationAgreement compensationAgreement"
    )
    Page<CompensationAgreement> findAllWithToOneRelationships(Pageable pageable);

    @Query("select compensationAgreement from CompensationAgreement compensationAgreement left join fetch compensationAgreement.clinic")
    List<CompensationAgreement> findAllWithToOneRelationships();

    @Query(
        "select compensationAgreement from CompensationAgreement compensationAgreement left join fetch compensationAgreement.clinic where compensationAgreement.id =:id"
    )
    Optional<CompensationAgreement> findOneWithToOneRelationships(@Param("id") Long id);
}
