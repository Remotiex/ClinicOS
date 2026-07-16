package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.PatientAccount;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Patient accounts are the PHONE (OTP, policy acceptance, blocking) and are scoped per clinic —
 * there is deliberately no cross-clinic patient graph (privacy / Egypt PDPL 151-2020).
 */
@Repository
public interface PatientAccountRepositoryEx extends JpaRepository<PatientAccount, Long> {
    Optional<PatientAccount> findOneByClinic_IdAndPhone(Long clinicId, String phone);

    /** S-05 "browse all" — every account in the clinic, paginated. Profiles fetched separately. */
    Page<PatientAccount> findByClinic_Id(Long clinicId, Pageable pageable);

    /**
     * S-05 search: an account matches if its OWN phone matches, or **any profile on it** matches by
     * name — a hit surfaces the whole family, same as the exact-phone lookup already does.
     *
     * <p>Deliberately a DB query, not Elasticsearch: the generated ES {@code search()} has no tenant
     * filter and would return patients from other clinics. At clinic scale a LIKE scan is ample.
     */
    @Query(
        "select distinct a from PatientAccount a where a.clinic.id = :clinicId and (" +
            "a.phone like concat('%', :q, '%') or " +
            "exists (select 1 from PatientProfile p where p.account = a and lower(p.fullName) like lower(concat('%', :q, '%')))" +
            ") order by a.phone asc"
    )
    List<PatientAccount> searchInClinic(@Param("clinicId") Long clinicId, @Param("q") String q, Pageable pageable);
}
