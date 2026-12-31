package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.CompensationAgreement;
import com.remotiex.clinicos.domain.enumeration.CompModel;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.MemberStatus;
import com.remotiex.clinicos.repository.ex.ClinicMemberRepositoryEx;
import com.remotiex.clinicos.repository.ex.ClinicRepositoryEx;
import com.remotiex.clinicos.repository.ex.CompensationAgreementRepositoryEx;
import com.remotiex.clinicos.repository.ex.LedgerTransactionRepositoryEx;
import com.remotiex.clinicos.service.ex.dto.CompensationDtoEx;
import com.remotiex.clinicos.service.ex.mapper.SetupMapperEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.CompensationVM;
import java.time.LocalDate;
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
    private final CompensationAllocatorEx allocator;
    private final LedgerTransactionRepositoryEx transactions;
    private final ClinicClockEx clock;

    public CompensationServiceEx(
        TenantContextEx tenant,
        ClinicRepositoryEx clinicRepositoryEx,
        ClinicMemberRepositoryEx clinicMemberRepositoryEx,
        CompensationAgreementRepositoryEx compensationRepositoryEx,
        CompensationAllocatorEx allocator,
        LedgerTransactionRepositoryEx transactions,
        ClinicClockEx clock
    ) {
        this.allocator = allocator;
        this.transactions = transactions;
        this.clock = clock;
        this.tenant = tenant;
        this.clinicRepositoryEx = clinicRepositoryEx;
        this.clinicMemberRepositoryEx = clinicMemberRepositoryEx;
        this.compensationRepositoryEx = compensationRepositoryEx;
    }

    public CompensationDtoEx create(Long clinicId, Long doctorMemberId, CompensationVM vm) {
        tenant.requireOwner(clinicId);
        ClinicMember doctor = requireDoctor(clinicId, doctorMemberId);
        requireNoSalaryMixUp(clinicId, doctorMemberId, vm);
        Clinic clinic = clinicRepositoryEx
            .findById(clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Clinic not found"));

        // Close the currently-open agreement the day before the new one starts.
        compensationRepositoryEx.findOneByClinic_IdAndDoctorMember_IdAndEffectiveToIsNull(clinicId, doctorMemberId).ifPresent(open -> {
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
        if (CompensationAllocatorEx.isMonthly(vm.getModel())) {
            allocator.monthlyTerms(agreement); // refuses incomplete terms now, not when the month is posted
        }
        compensationRepositoryEx.save(agreement);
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

    /**
     * A salary pays by the day, so moving to or from one can't reach back to a month that is already posted, or to
     * days whose visits were already shared the other way: the doctor would be paid twice for them, or not at all.
     */
    private void requireNoSalaryMixUp(Long clinicId, Long doctorMemberId, CompensationVM vm) {
        boolean fromSalary = compensationRepositoryEx
            .findByClinic_IdAndDoctorMember_IdOrderByEffectiveFromDesc(clinicId, doctorMemberId)
            .stream()
            .filter(a -> CompensationAllocatorEx.isMonthly(a.getModel()))
            .anyMatch(a -> a.getEffectiveTo() == null || !a.getEffectiveTo().isBefore(vm.getEffectiveFrom()));
        if (!fromSalary && !CompensationAllocatorEx.isMonthly(vm.getModel())) {
            return;
        }
        if (
            vm.getEffectiveFrom().isBefore(clock.today().withDayOfMonth(1)) ||
            transactions.existsByShiftInstance_DoctorMember_IdAndShiftInstance_DateGreaterThanEqual(doctorMemberId, vm.getEffectiveFrom())
        ) {
            throw new BadRequestAlertException("Money was already shared for these days", "compensation", "salarytooearly");
        }
    }

    /**
     * Someone who is deactivated stops earning a salary that day. Activated again the same day, nothing has changed;
     * later, the owner sets their pay again.
     */
    public void onStatusChange(ClinicMember member, MemberStatus status) {
        if (member.getRole() != MemberRole.DOCTOR) {
            return;
        }
        LocalDate today = clock.today();
        compensationRepositoryEx
            .findByClinic_IdAndDoctorMember_IdOrderByEffectiveFromDesc(member.getClinic().getId(), member.getId())
            .stream()
            .findFirst()
            .filter(a -> CompensationAllocatorEx.isMonthly(a.getModel()))
            .ifPresent(a -> {
                if (status == MemberStatus.DEACTIVATED && a.getEffectiveTo() == null) {
                    a.setEffectiveTo(today);
                } else if (status == MemberStatus.ACTIVE && today.equals(a.getEffectiveTo())) {
                    a.setEffectiveTo(null);
                }
            });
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
