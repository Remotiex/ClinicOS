package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.PatientProfile;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    /** Paginated list of every profile in the clinic (S-05 "browse all" — no query typed yet). */
    @EntityGraph(attributePaths = "account")
    Page<PatientProfile> findByClinic_Id(Long clinicId, Pageable pageable);

    /**
     * S-05 search by NAME or phone, constrained to the clinic.
     *
     * <p>Deliberately a DB query, not Elasticsearch: the generated ES {@code search()} has no tenant
     * filter and would return patients from other clinics. At clinic scale a LIKE scan is ample.
     */
    @EntityGraph(attributePaths = "account")
    @Query(
        "select p from PatientProfile p join p.account a " +
            "where p.clinic.id = :clinicId " +
            "and (lower(p.fullName) like lower(concat('%', :q, '%')) or a.phone like concat('%', :q, '%')) " +
            "order by p.fullName asc"
    )
    List<PatientProfile> searchInClinic(@Param("clinicId") Long clinicId, @Param("q") String q, Pageable pageable);
}
