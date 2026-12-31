package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.SubscriptionSettings;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the SubscriptionSettings entity.
 */
@SuppressWarnings("unused")
@Repository
public interface SubscriptionSettingsRepository extends JpaRepository<SubscriptionSettings, Long> {}
