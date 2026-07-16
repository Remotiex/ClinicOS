package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.PatientProfile;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Patient profiles are the PEOPLE behind a phone (FR-41 family profiles — a mother books for her
 * children). Visit history / no-show counts are per profile, not per phone.
 */
@Repository
public interface PatientProfileRepositoryEx extends JpaRepository<PatientProfile, Long> {
    List<PatientProfile> findByAccount_IdOrderByIdAsc(Long accountId);

    @EntityGraph(attributePaths = "account")
    Optional<PatientProfile> findOneByIdAndClinic_Id(Long id, Long clinicId);

    /** Offline idempotency: a profile quick-created on the phone carries a clientId UUID. */
    Optional<PatientProfile> findOneByClientId(UUID clientId);

    /**
     * Every profile belonging to a page of accounts — batched (one query, not N+1) for
     * {@code /patients/search} and {@code /patients/list}, which return accounts with their family
     * profiles nested underneath.
     */
    List<PatientProfile> findByAccount_IdIn(Collection<Long> accountIds);
}
