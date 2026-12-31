package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.SubscriptionCard;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the SubscriptionCard entity.
 */
@SuppressWarnings("unused")
@Repository
public interface SubscriptionCardRepository extends JpaRepository<SubscriptionCard, Long> {}
