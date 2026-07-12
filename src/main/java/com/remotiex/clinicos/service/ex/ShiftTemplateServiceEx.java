package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.ShiftTemplate;
import com.remotiex.clinicos.domain.enumeration.BookingMode;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.repository.ex.ClinicMemberRepositoryEx;
import com.remotiex.clinicos.repository.ex.ClinicRepositoryEx;
import com.remotiex.clinicos.repository.ex.ShiftTemplateRepositoryEx;
import com.remotiex.clinicos.repository.search.ShiftTemplateSearchRepository;
import com.remotiex.clinicos.service.ex.dto.ShiftTemplateDtoEx;
import com.remotiex.clinicos.service.ex.mapper.SetupMapperEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.ShiftTemplateVM;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Recurring weekly shift templates per doctor. Owner writes; any active member reads (booking needs them). */
@Service
@Transactional
public class ShiftTemplateServiceEx {

    private final TenantContextEx tenant;
    private final ClinicRepositoryEx clinicRepositoryEx;
    private final ClinicMemberRepositoryEx clinicMemberRepositoryEx;
    private final ShiftTemplateRepositoryEx shiftTemplateRepositoryEx;
    private final ShiftTemplateSearchRepository shiftTemplateSearchRepository;
    private final AfterCommitExecutorEx afterCommit;

    public ShiftTemplateServiceEx(
        TenantContextEx tenant,
        ClinicRepositoryEx clinicRepositoryEx,
        ClinicMemberRepositoryEx clinicMemberRepositoryEx,
        ShiftTemplateRepositoryEx shiftTemplateRepositoryEx,
        ShiftTemplateSearchRepository shiftTemplateSearchRepository,
        AfterCommitExecutorEx afterCommit
    ) {
        this.tenant = tenant;
        this.clinicRepositoryEx = clinicRepositoryEx;
        this.clinicMemberRepositoryEx = clinicMemberRepositoryEx;
        this.shiftTemplateRepositoryEx = shiftTemplateRepositoryEx;
        this.shiftTemplateSearchRepository = shiftTemplateSearchRepository;
        this.afterCommit = afterCommit;
    }

    public ShiftTemplateDtoEx create(Long clinicId, ShiftTemplateVM vm) {
        tenant.requireOwner(clinicId);
        Clinic clinic = clinicRepositoryEx
            .findById(clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Clinic not found"));
        ClinicMember doctor = requireDoctor(clinicId, vm.getDoctorMemberId());

        ShiftTemplate template = new ShiftTemplate()
            .clinic(clinic)
            .doctorMember(doctor)
            .weekday(vm.getWeekday())
            .startTime(vm.getStartTime())
            .endTime(vm.getEndTime())
            .capacity(vm.getCapacity())
            .bookingMode(vm.getBookingMode() != null ? vm.getBookingMode() : BookingMode.NUMBER)
            .active(vm.getActive() == null || vm.getActive());
        shiftTemplateRepositoryEx.save(template);
        afterCommit.run(() -> shiftTemplateSearchRepository.index(template));
        return toDto(template);
    }

    public ShiftTemplateDtoEx update(Long clinicId, Long shiftId, ShiftTemplateVM vm) {
        tenant.requireOwner(clinicId);
        ShiftTemplate template = shiftTemplateRepositoryEx
            .findOneByIdAndClinic_Id(shiftId, clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shift not found"));
        ClinicMember doctor = requireDoctor(clinicId, vm.getDoctorMemberId());

        template
            .doctorMember(doctor)
            .weekday(vm.getWeekday())
            .startTime(vm.getStartTime())
            .endTime(vm.getEndTime())
            .capacity(vm.getCapacity())
            .bookingMode(vm.getBookingMode() != null ? vm.getBookingMode() : BookingMode.NUMBER)
            .active(vm.getActive() == null || vm.getActive());
        shiftTemplateRepositoryEx.save(template);
        afterCommit.run(() -> shiftTemplateSearchRepository.index(template));
        return toDto(template);
    }

    @Transactional(readOnly = true)
    public List<ShiftTemplateDtoEx> list(Long clinicId, Long doctorMemberId) {
        tenant.requireMember(clinicId);
        List<ShiftTemplate> templates = doctorMemberId != null
            ? shiftTemplateRepositoryEx.findByClinic_IdAndDoctorMember_IdOrderByWeekdayAscStartTimeAsc(clinicId, doctorMemberId)
            : shiftTemplateRepositoryEx.findByClinic_IdOrderByWeekdayAscStartTimeAsc(clinicId);
        return templates.stream().map(ShiftTemplateServiceEx::toDto).toList();
    }

    private ClinicMember requireDoctor(Long clinicId, Long doctorMemberId) {
        return clinicMemberRepositoryEx
            .findOneByIdAndClinic_Id(doctorMemberId, clinicId)
            .filter(m -> m.getRole() == MemberRole.DOCTOR)
            .orElseThrow(() -> new BadRequestAlertException("doctorMemberId is not a doctor of this clinic", "shiftTemplate", "invaliddoctor"));
    }

    private static ShiftTemplateDtoEx toDto(ShiftTemplate t) {
        return SetupMapperEx.from(t);
    }
}
