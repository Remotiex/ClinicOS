package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.SubscriptionInvoice;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the SubscriptionInvoice entity.
 */
@SuppressWarnings("unused")
@Repository
public interface SubscriptionInvoiceRepository extends JpaRepository<SubscriptionInvoice, Long> {}
