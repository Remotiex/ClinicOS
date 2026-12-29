package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.PaymobCallback;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the PaymobCallback entity.
 */
@SuppressWarnings("unused")
@Repository
public interface PaymobCallbackRepository extends JpaRepository<PaymobCallback, Long> {}
