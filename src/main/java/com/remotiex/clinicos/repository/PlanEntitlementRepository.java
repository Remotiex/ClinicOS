package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.PlanEntitlement;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the PlanEntitlement entity.
 */
@SuppressWarnings("unused")
@Repository
public interface PlanEntitlementRepository extends JpaRepository<PlanEntitlement, Long> {}
