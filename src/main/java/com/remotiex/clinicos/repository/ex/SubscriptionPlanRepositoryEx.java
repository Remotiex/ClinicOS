package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.SubscriptionPlan;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Custom ({@code Ex}) queries for {@link SubscriptionPlan}. */
@Repository
public interface SubscriptionPlanRepositoryEx extends JpaRepository<SubscriptionPlan, Long> {
    /** The plans anyone can choose, cheapest first. */
    List<SubscriptionPlan> findByIsPublicTrueOrderByPriceAsc();
}
