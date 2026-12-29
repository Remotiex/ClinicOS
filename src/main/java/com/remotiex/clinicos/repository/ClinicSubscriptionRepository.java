package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.ClinicSubscription;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ClinicSubscription entity.
 */
@Repository
public interface ClinicSubscriptionRepository extends JpaRepository<ClinicSubscription, Long> {
    default Optional<ClinicSubscription> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<ClinicSubscription> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<ClinicSubscription> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select clinicSubscription from ClinicSubscription clinicSubscription left join fetch clinicSubscription.clinic left join fetch clinicSubscription.plan left join fetch clinicSubscription.nextPlan",
        countQuery = "select count(clinicSubscription) from ClinicSubscription clinicSubscription"
    )
    Page<ClinicSubscription> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select clinicSubscription from ClinicSubscription clinicSubscription left join fetch clinicSubscription.clinic left join fetch clinicSubscription.plan left join fetch clinicSubscription.nextPlan"
    )
    List<ClinicSubscription> findAllWithToOneRelationships();

    @Query(
        "select clinicSubscription from ClinicSubscription clinicSubscription left join fetch clinicSubscription.clinic left join fetch clinicSubscription.plan left join fetch clinicSubscription.nextPlan where clinicSubscription.id =:id"
    )
    Optional<ClinicSubscription> findOneWithToOneRelationships(@Param("id") Long id);
}
