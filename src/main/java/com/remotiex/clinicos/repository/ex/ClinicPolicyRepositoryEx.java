package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.ClinicPolicy;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Custom ({@code Ex}) repository for versioned clinic booking policies. Clinic-scoped. */
@Repository
public interface ClinicPolicyRepositoryEx extends JpaRepository<ClinicPolicy, Long> {
    Optional<ClinicPolicy> findOneByClinic_IdAndActiveIsTrue(Long clinicId);

    Optional<ClinicPolicy> findFirstByClinic_IdOrderByVersionDesc(Long clinicId);
}
