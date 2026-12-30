package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.SubscriptionInvoice;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the SubscriptionInvoice entity.
 */
@Repository
public interface SubscriptionInvoiceRepository extends JpaRepository<SubscriptionInvoice, Long> {
    default Optional<SubscriptionInvoice> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<SubscriptionInvoice> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<SubscriptionInvoice> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select subscriptionInvoice from SubscriptionInvoice subscriptionInvoice left join fetch subscriptionInvoice.plan",
        countQuery = "select count(subscriptionInvoice) from SubscriptionInvoice subscriptionInvoice"
    )
    Page<SubscriptionInvoice> findAllWithToOneRelationships(Pageable pageable);

    @Query("select subscriptionInvoice from SubscriptionInvoice subscriptionInvoice left join fetch subscriptionInvoice.plan")
    List<SubscriptionInvoice> findAllWithToOneRelationships();

    @Query(
        "select subscriptionInvoice from SubscriptionInvoice subscriptionInvoice left join fetch subscriptionInvoice.plan where subscriptionInvoice.id =:id"
    )
    Optional<SubscriptionInvoice> findOneWithToOneRelationships(@Param("id") Long id);
}
