package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.PlanEntitlement;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Custom ({@code Ex}) queries for {@link PlanEntitlement}. */
@Repository
public interface PlanEntitlementRepositoryEx extends JpaRepository<PlanEntitlement, Long> {
    List<PlanEntitlement> findByPlanVersion_IdIn(Collection<Long> versionIds);
}
