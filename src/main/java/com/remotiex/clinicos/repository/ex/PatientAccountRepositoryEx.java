package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.PatientAccount;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Patient accounts are the PHONE (OTP, policy acceptance, blocking) and are scoped per clinic —
 * there is deliberately no cross-clinic patient graph (privacy / Egypt PDPL 151-2020).
 */
@Repository
public interface PatientAccountRepositoryEx extends JpaRepository<PatientAccount, Long> {
    Optional<PatientAccount> findOneByClinic_IdAndPhone(Long clinicId, String phone);
}
