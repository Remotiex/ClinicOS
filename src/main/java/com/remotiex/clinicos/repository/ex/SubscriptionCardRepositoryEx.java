package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.SubscriptionCard;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Custom ({@code Ex}) queries for {@link SubscriptionCard}. */
@Repository
public interface SubscriptionCardRepositoryEx extends JpaRepository<SubscriptionCard, Long> {
    /** The cards that can be charged, the default one first. */
    List<SubscriptionCard> findBySubscription_IdAndRemovedAtIsNullOrderByIsDefaultDescIdDesc(Long subscriptionId);
}
