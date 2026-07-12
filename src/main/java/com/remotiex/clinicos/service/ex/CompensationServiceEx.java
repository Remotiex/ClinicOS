package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.CompensationAgreement;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.repository.ex.ClinicMemberRepositoryEx;
import com.remotiex.clinicos.repository.ex.ClinicRepositoryEx;
import com.remotiex.clinicos.repository.ex.CompensationAgreementRepositoryEx;
import com.remotiex.clinicos.repository.search.CompensationAgreementSearchRepository;
import com.remotiex.clinicos.service.ex.dto.CompensationDtoEx;
import com.remotiex.clinicos.service.ex.mapper.SetupMapperEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.CompensationVM;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Doctor compensation agreements — the input to the settlement layer. Time-sliced: publishing a new
 * agreement closes the previously open one, so the agreement effective on a visit date is unambiguous.
 * Owner-only (compensation terms are the sharpest money-visibility boundary).
 */
@Service
@Transactional
public class CompensationServiceEx {

    private final TenantContextEx tenant;
    private final ClinicRepositoryEx clinicRepositoryEx;
    private final ClinicMemberRepositoryEx clinicMemberRepositoryEx;
    private final CompensationAgreementRepositoryEx compensationRepositoryEx;
    private final CompensationAgreementSearchRepository compensationSearchRepository;
    private final AfterCommitExecutorEx afterCommit;

    public CompensationServiceEx(
        TenantContextEx tenant,
        ClinicRepositoryEx clinicRepositoryEx,
        ClinicMemberRepositoryEx clinicMemberRepositoryEx,
        CompensationAgreementRepositoryEx compensationRepositoryEx,
        CompensationAgreementSearchRepository compensationSearchRepository,
        AfterCommitExecutorEx afterCommit
    ) {
        this.tenant = tenant;
        this.clinicRepositoryEx = clinicRepositoryEx;
        this.clinicMemberRepositoryEx = clinicMemberRepositoryEx;
        this.compensationRepositoryEx = compensationRepositoryEx;
        this.compensationSearchRepository = compensationSearchRepository;
        this.afterCommit = afterCommit;
    }

    public CompensationDtoEx create(Long clinicId, Long doctorMemberId, CompensationVM vm) {
        tenant.requireOwner(clinicId);
        ClinicMember doctor = requireDoctor(clinicId, doctorMemberId);
        Clinic clinic = clinicRepositoryEx
            .findById(clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Clinic not found"));

        // Close the currently-open agreement the day before the new one starts.
        compensationRepositoryEx
            .findOneByClinic_IdAndDoctorMember_IdAndEffectiveToIsNull(clinicId, doctorMemberId)
            .ifPresent(open -> {
                if (open.getEffectiveTo() == null) {
                    open.setEffectiveTo(vm.getEffectiveFrom().minusDays(1));
                    compensationRepositoryEx.save(open);
                }
            });

        CompensationAgreement agreement = new CompensationAgreement()
            .clinic(clinic)
            .doctorMember(doctor)
            .model(vm.getModel())
            .paramsJson(vm.getParamsJson())
            .collectionBy(vm.getCollectionBy())
            .effectiveFrom(vm.getEffectiveFrom())
            .effectiveTo(vm.getEffectiveTo());
        compensationRepositoryEx.save(agreement);
        afterCommit.run(() -> compensationSearchRepository.index(agreement));
        return toDto(agreement);
    }

    @Transactional(readOnly = true)
    public List<CompensationDtoEx> list(Long clinicId, Long doctorMemberId) {
        tenant.requireOwner(clinicId);
        requireDoctor(clinicId, doctorMemberId);
        return compensationRepositoryEx
            .findByClinic_IdAndDoctorMember_IdOrderByEffectiveFromDesc(clinicId, doctorMemberId)
            .stream()
            .map(CompensationServiceEx::toDto)
            .toList();
    }

    private ClinicMember requireDoctor(Long clinicId, Long doctorMemberId) {
        return clinicMemberRepositoryEx
            .findOneByIdAndClinic_Id(doctorMemberId, clinicId)
            .filter(m -> m.getRole() == MemberRole.DOCTOR)
            .orElseThrow(() -> new BadRequestAlertException("Not a doctor of this clinic", "compensation", "invaliddoctor"));
    }

    private static CompensationDtoEx toDto(CompensationAgreement a) {
        return SetupMapperEx.from(a);
    }
}
