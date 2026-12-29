package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.SubscriptionPayment;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the SubscriptionPayment entity.
 */
@SuppressWarnings("unused")
@Repository
public interface SubscriptionPaymentRepository extends JpaRepository<SubscriptionPayment, Long> {}
