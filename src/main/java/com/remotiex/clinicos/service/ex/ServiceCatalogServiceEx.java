package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.ServiceItem;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.repository.ex.ClinicMemberRepositoryEx;
import com.remotiex.clinicos.repository.ex.ClinicRepositoryEx;
import com.remotiex.clinicos.repository.ex.ServiceItemRepositoryEx;
import com.remotiex.clinicos.repository.search.ServiceItemSearchRepository;
import com.remotiex.clinicos.service.ex.dto.ServiceItemDtoEx;
import com.remotiex.clinicos.service.ex.mapper.SetupMapperEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.ServiceItemVM;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** The clinic price list (كشف/استشارة/procedure/file fee), clinic- or doctor-scoped. */
@Service
@Transactional
public class ServiceCatalogServiceEx {

    private final TenantContextEx tenant;
    private final ClinicRepositoryEx clinicRepositoryEx;
    private final ClinicMemberRepositoryEx clinicMemberRepositoryEx;
    private final ServiceItemRepositoryEx serviceItemRepositoryEx;
    private final ServiceItemSearchRepository serviceItemSearchRepository;
    private final AfterCommitExecutorEx afterCommit;

    public ServiceCatalogServiceEx(
        TenantContextEx tenant,
        ClinicRepositoryEx clinicRepositoryEx,
        ClinicMemberRepositoryEx clinicMemberRepositoryEx,
        ServiceItemRepositoryEx serviceItemRepositoryEx,
        ServiceItemSearchRepository serviceItemSearchRepository,
        AfterCommitExecutorEx afterCommit
    ) {
        this.tenant = tenant;
        this.clinicRepositoryEx = clinicRepositoryEx;
        this.clinicMemberRepositoryEx = clinicMemberRepositoryEx;
        this.serviceItemRepositoryEx = serviceItemRepositoryEx;
        this.serviceItemSearchRepository = serviceItemSearchRepository;
        this.afterCommit = afterCommit;
    }

    public ServiceItemDtoEx create(Long clinicId, ServiceItemVM vm) {
        tenant.requireOwner(clinicId);
        Clinic clinic = clinicRepositoryEx
            .findById(clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Clinic not found"));
        ClinicMember doctor = resolveDoctor(clinicId, vm.getDoctorMemberId());

        ServiceItem item = new ServiceItem()
            .clinic(clinic)
            .doctorMember(doctor)
            .kind(vm.getKind())
            .nameAr(vm.getNameAr())
            .price(vm.getPrice())
            .followupWindowDays(vm.getFollowupWindowDays())
            .followupPrice(vm.getFollowupPrice())
            .active(vm.getActive() == null || vm.getActive());
        serviceItemRepositoryEx.save(item);
        afterCommit.run(() -> serviceItemSearchRepository.index(item));
        return toDto(item);
    }

    public ServiceItemDtoEx update(Long clinicId, Long serviceId, ServiceItemVM vm) {
        tenant.requireOwner(clinicId);
        ServiceItem item = serviceItemRepositoryEx
            .findOneByIdAndClinic_Id(serviceId, clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Service not found"));
        ClinicMember doctor = resolveDoctor(clinicId, vm.getDoctorMemberId());

        item
            .doctorMember(doctor)
            .kind(vm.getKind())
            .nameAr(vm.getNameAr())
            .price(vm.getPrice())
            .followupWindowDays(vm.getFollowupWindowDays())
            .followupPrice(vm.getFollowupPrice())
            .active(vm.getActive() == null || vm.getActive());
        serviceItemRepositoryEx.save(item);
        afterCommit.run(() -> serviceItemSearchRepository.index(item));
        return toDto(item);
    }

    @Transactional(readOnly = true)
    public List<ServiceItemDtoEx> list(Long clinicId, Long doctorMemberId) {
        tenant.requireMember(clinicId);
        List<ServiceItem> items = doctorMemberId != null
            ? serviceItemRepositoryEx.findByClinic_IdAndDoctorMember_IdOrderByIdAsc(clinicId, doctorMemberId)
            : serviceItemRepositoryEx.findByClinic_IdOrderByIdAsc(clinicId);
        return items.stream().map(ServiceCatalogServiceEx::toDto).toList();
    }

    /** Validates that a supplied doctorMemberId is a DOCTOR of this clinic; null = clinic-level item. */
    private ClinicMember resolveDoctor(Long clinicId, Long doctorMemberId) {
        if (doctorMemberId == null) {
            return null;
        }
        return clinicMemberRepositoryEx
            .findOneByIdAndClinic_Id(doctorMemberId, clinicId)
            .filter(m -> m.getRole() == MemberRole.DOCTOR)
            .orElseThrow(() -> new BadRequestAlertException("doctorMemberId is not a doctor of this clinic", "serviceItem", "invaliddoctor"));
    }

    private static ServiceItemDtoEx toDto(ServiceItem s) {
        return SetupMapperEx.from(s);
    }
}
