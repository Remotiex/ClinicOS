package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.PaymobAttempt;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the PaymobAttempt entity.
 */
@SuppressWarnings("unused")
@Repository
public interface PaymobAttemptRepository extends JpaRepository<PaymobAttempt, Long> {}
