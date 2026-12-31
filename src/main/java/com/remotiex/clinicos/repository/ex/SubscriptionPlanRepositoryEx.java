package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.SubscriptionPlan;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/** Custom ({@code Ex}) queries for {@link SubscriptionPlan}. */
@Repository
public interface SubscriptionPlanRepositoryEx extends JpaRepository<SubscriptionPlan, Long> {
    List<SubscriptionPlan> findByIsPublicTrueOrderByIdAsc();

    Optional<SubscriptionPlan> findOneByCodeAndIsPublicTrue(String code);

    boolean existsByCode(String code);

    /** Every change to a package takes this lock first, so two people can't publish at once. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from SubscriptionPlan p where p.id = :id and p.isPublic = true")
    Optional<SubscriptionPlan> lockPublic(@Param("id") Long id);
}
