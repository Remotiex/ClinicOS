package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.FeatureSwitch;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the FeatureSwitch entity.
 */
@SuppressWarnings("unused")
@Repository
public interface FeatureSwitchRepository extends JpaRepository<FeatureSwitch, Long> {}
