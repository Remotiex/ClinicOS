package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.SubscriptionEvent;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Custom ({@code Ex}) queries for {@link SubscriptionEvent}. */
@Repository
public interface SubscriptionEventRepositoryEx extends JpaRepository<SubscriptionEvent, Long> {
    List<SubscriptionEvent> findTop50BySubscription_IdOrderByIdDesc(Long subscriptionId);
}
