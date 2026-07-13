package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.LedgerAccount;
import com.remotiex.clinicos.domain.PatientAccount;
import com.remotiex.clinicos.domain.enumeration.LedgerAccountType;
import com.remotiex.clinicos.repository.ex.LedgerAccountRepositoryEx;
import com.remotiex.clinicos.repository.search.LedgerAccountSearchRepository;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * Find-or-create ledger accounts. Identity is (clinic, type, doctor?, patient?), backed by a unique
 * index over generated NULL→0 columns — so a duplicate account can't be created even under a race.
 */
@Service
public class LedgerAccountProvisionerEx {

    private final LedgerAccountRepositoryEx ledgerAccountRepositoryEx;
    private final LedgerAccountSearchRepository ledgerAccountSearchRepository;
    private final AfterCommitExecutorEx afterCommit;

    public LedgerAccountProvisionerEx(
        LedgerAccountRepositoryEx ledgerAccountRepositoryEx,
        LedgerAccountSearchRepository ledgerAccountSearchRepository,
        AfterCommitExecutorEx afterCommit
    ) {
        this.ledgerAccountRepositoryEx = ledgerAccountRepositoryEx;
        this.ledgerAccountSearchRepository = ledgerAccountSearchRepository;
        this.afterCommit = afterCommit;
    }

    /** Clinic-level: CLINIC_CASH, CLINIC_REVENUE, RENT_INCOME. */
    public LedgerAccount clinicAccount(Clinic clinic, LedgerAccountType type) {
        return ledgerAccountRepositoryEx
            .findOneByClinic_IdAndTypeAndDoctorMemberIsNullAndPatientAccountIsNull(clinic.getId(), type)
            .orElseGet(() -> create(new LedgerAccount().clinic(clinic).type(type)));
    }

    /** Per doctor: DOCTOR_PAYABLE. Sign carries direction — negative = clinic owes the doctor. */
    public LedgerAccount doctorAccount(Clinic clinic, LedgerAccountType type, ClinicMember doctorMember) {
        return ledgerAccountRepositoryEx
            .findOneByClinic_IdAndTypeAndDoctorMember_IdAndPatientAccountIsNull(clinic.getId(), type, doctorMember.getId())
            .orElseGet(() -> create(new LedgerAccount().clinic(clinic).type(type).doctorMember(doctorMember)));
    }

    /**
     * READ-ONLY lookup — never creates.
     *
     * <p>Use this from any {@code @Transactional(readOnly = true)} path. The creating variants above
     * issue an INSERT, which a read-only connection rejects outright ("Connection is read-only") — that
     * is what made a brand-new doctor's settlement page 500 before his first payment existed.
     *
     * <p>An absent account is not an error: it means <b>no money has ever moved</b> for this doctor, so
     * the correct answer is an empty/zero report, not a crash.
     */
    public Optional<LedgerAccount> findDoctorAccount(Long clinicId, LedgerAccountType type, Long doctorMemberId) {
        return ledgerAccountRepositoryEx.findOneByClinic_IdAndTypeAndDoctorMember_IdAndPatientAccountIsNull(clinicId, type, doctorMemberId);
    }

    /** READ-ONLY lookup for clinic-level accounts (CLINIC_CASH, CLINIC_REVENUE, RENT_INCOME). */
    public Optional<LedgerAccount> findClinicAccount(Long clinicId, LedgerAccountType type) {
        return ledgerAccountRepositoryEx.findOneByClinic_IdAndTypeAndDoctorMemberIsNullAndPatientAccountIsNull(clinicId, type);
    }

    /** Per patient: PATIENT_CREDIT (prepayments, credits, and balances-due as receivables). */
    public LedgerAccount patientAccount(Clinic clinic, LedgerAccountType type, PatientAccount patient) {
        return ledgerAccountRepositoryEx
            .findOneByClinic_IdAndTypeAndPatientAccount_IdAndDoctorMemberIsNull(clinic.getId(), type, patient.getId())
            .orElseGet(() -> create(new LedgerAccount().clinic(clinic).type(type).patientAccount(patient)));
    }

    private LedgerAccount create(LedgerAccount account) {
        ledgerAccountRepositoryEx.save(account);
        afterCommit.run(() -> ledgerAccountSearchRepository.index(account));
        return account;
    }
}
