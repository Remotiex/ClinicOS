package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.SubscriptionPlanVersion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the SubscriptionPlanVersion entity.
 */
@Repository
public interface SubscriptionPlanVersionRepository extends JpaRepository<SubscriptionPlanVersion, Long> {
    default Optional<SubscriptionPlanVersion> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<SubscriptionPlanVersion> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<SubscriptionPlanVersion> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select subscriptionPlanVersion from SubscriptionPlanVersion subscriptionPlanVersion left join fetch subscriptionPlanVersion.plan",
        countQuery = "select count(subscriptionPlanVersion) from SubscriptionPlanVersion subscriptionPlanVersion"
    )
    Page<SubscriptionPlanVersion> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select subscriptionPlanVersion from SubscriptionPlanVersion subscriptionPlanVersion left join fetch subscriptionPlanVersion.plan"
    )
    List<SubscriptionPlanVersion> findAllWithToOneRelationships();

    @Query(
        "select subscriptionPlanVersion from SubscriptionPlanVersion subscriptionPlanVersion left join fetch subscriptionPlanVersion.plan where subscriptionPlanVersion.id =:id"
    )
    Optional<SubscriptionPlanVersion> findOneWithToOneRelationships(@Param("id") Long id);
}
