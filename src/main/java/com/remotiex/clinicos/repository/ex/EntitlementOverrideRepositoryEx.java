package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.EntitlementOverride;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/** Custom ({@code Ex}) queries for {@link EntitlementOverride}. */
@Repository
public interface EntitlementOverrideRepositoryEx extends JpaRepository<EntitlementOverride, Long> {
    /** The clinic's exceptions that count on this day. At most one per feature. */
    @Query(
        "select o from EntitlementOverride o where o.clinic.id = :clinicId and o.endedAt is null and (o.lastDay is null or o.lastDay >= :day)"
    )
    List<EntitlementOverride> findValid(@Param("clinicId") Long clinicId, @Param("day") LocalDate day);

    Optional<EntitlementOverride> findOneByIdAndClinic_Id(Long id, Long clinicId);
}
