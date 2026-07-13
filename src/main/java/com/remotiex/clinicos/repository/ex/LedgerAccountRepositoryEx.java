package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.LedgerAccount;
import com.remotiex.clinicos.domain.enumeration.LedgerAccountType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * A ledger account is identified by (clinic, type, doctor?, patient?). The three finders below cover
 * the three shapes: clinic-level (CLINIC_CASH, CLINIC_REVENUE, RENT_INCOME), doctor-scoped
 * (DOCTOR_PAYABLE), and patient-scoped (PATIENT_CREDIT).
 */
@Repository
public interface LedgerAccountRepositoryEx extends JpaRepository<LedgerAccount, Long> {
    Optional<LedgerAccount> findOneByClinic_IdAndTypeAndDoctorMemberIsNullAndPatientAccountIsNull(Long clinicId, LedgerAccountType type);

    Optional<LedgerAccount> findOneByClinic_IdAndTypeAndDoctorMember_IdAndPatientAccountIsNull(
        Long clinicId,
        LedgerAccountType type,
        Long doctorMemberId
    );

    Optional<LedgerAccount> findOneByClinic_IdAndTypeAndPatientAccount_IdAndDoctorMemberIsNull(
        Long clinicId,
        LedgerAccountType type,
        Long patientAccountId
    );

    List<LedgerAccount> findByClinic_IdAndType(Long clinicId, LedgerAccountType type);
}
