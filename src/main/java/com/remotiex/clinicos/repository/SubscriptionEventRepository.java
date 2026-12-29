package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.SubscriptionEvent;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the SubscriptionEvent entity.
 */
@SuppressWarnings("unused")
@Repository
public interface SubscriptionEventRepository extends JpaRepository<SubscriptionEvent, Long> {}
