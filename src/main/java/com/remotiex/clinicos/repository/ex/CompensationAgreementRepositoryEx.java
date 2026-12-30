package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.CompensationAgreement;
import com.remotiex.clinicos.domain.enumeration.CompModel;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/** Custom ({@code Ex}) repository for doctor compensation agreements. Clinic-scoped. */
@Repository
public interface CompensationAgreementRepositoryEx extends JpaRepository<CompensationAgreement, Long> {
    List<CompensationAgreement> findByClinic_IdAndDoctorMember_IdOrderByEffectiveFromDesc(Long clinicId, Long doctorMemberId);

    /** All agreements in a clinic (for the admin overview), grouped by doctor, newest slice first. */
    List<CompensationAgreement> findByClinic_IdOrderByDoctorMember_IdAscEffectiveFromDesc(Long clinicId);

    /** The currently-open agreement (no end date) for a doctor, if any. */
    Optional<CompensationAgreement> findOneByClinic_IdAndDoctorMember_IdAndEffectiveToIsNull(Long clinicId, Long doctorMemberId);

    /** Every doctor's currently-open agreement in a clinic — the "live" comp state to copy/report on. */
    List<CompensationAgreement> findByClinic_IdAndEffectiveToIsNull(Long clinicId);

    boolean existsByClinic_Id(Long clinicId);

    @Query("select distinct a.doctorMember.id from CompensationAgreement a where a.model in :models")
    List<Long> doctorsPaidBy(@Param("models") Collection<CompModel> models);
}
