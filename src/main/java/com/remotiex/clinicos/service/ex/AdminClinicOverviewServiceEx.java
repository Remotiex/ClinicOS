package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.repository.ex.ClinicMemberRepositoryEx;
import com.remotiex.clinicos.repository.ex.ClinicPolicyRepositoryEx;
import com.remotiex.clinicos.repository.ex.ClinicRepositoryEx;
import com.remotiex.clinicos.repository.ex.CompensationAgreementRepositoryEx;
import com.remotiex.clinicos.repository.ex.ServiceItemRepositoryEx;
import com.remotiex.clinicos.repository.ex.ShiftTemplateRepositoryEx;
import com.remotiex.clinicos.service.ex.dto.AdminClinicOverviewDtoEx;
import com.remotiex.clinicos.service.ex.mapper.SetupMapperEx;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Super-admin read-only view of a clinic's full setup. Cross-tenant by design (platform admin),
 * so it deliberately does NOT go through {@link TenantContextEx} — access is gated at the URL layer
 * ({@code SecurityConfigurationEx}: the ClinicOS team). Read-only; never mutates tenant data.
 */
@Service
@Transactional(readOnly = true)
public class AdminClinicOverviewServiceEx {

    private final ClinicRepositoryEx clinicRepositoryEx;
    private final ClinicPolicyRepositoryEx clinicPolicyRepositoryEx;
    private final ClinicMemberRepositoryEx clinicMemberRepositoryEx;
    private final ServiceItemRepositoryEx serviceItemRepositoryEx;
    private final ShiftTemplateRepositoryEx shiftTemplateRepositoryEx;
    private final CompensationAgreementRepositoryEx compensationRepositoryEx;
    private final AdminClinicListServiceEx clinicList;

    public AdminClinicOverviewServiceEx(
        ClinicRepositoryEx clinicRepositoryEx,
        ClinicPolicyRepositoryEx clinicPolicyRepositoryEx,
        ClinicMemberRepositoryEx clinicMemberRepositoryEx,
        ServiceItemRepositoryEx serviceItemRepositoryEx,
        ShiftTemplateRepositoryEx shiftTemplateRepositoryEx,
        CompensationAgreementRepositoryEx compensationRepositoryEx,
        AdminClinicListServiceEx clinicList
    ) {
        this.clinicRepositoryEx = clinicRepositoryEx;
        this.clinicPolicyRepositoryEx = clinicPolicyRepositoryEx;
        this.clinicMemberRepositoryEx = clinicMemberRepositoryEx;
        this.serviceItemRepositoryEx = serviceItemRepositoryEx;
        this.shiftTemplateRepositoryEx = shiftTemplateRepositoryEx;
        this.compensationRepositoryEx = compensationRepositoryEx;
        this.clinicList = clinicList;
    }

    public AdminClinicOverviewDtoEx overview(Long clinicId) {
        Clinic clinic = clinicRepositoryEx
            .findById(clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Clinic not found"));

        return new AdminClinicOverviewDtoEx(
            clinicList.row(clinic),
            SetupMapperEx.from(clinic),
            clinicPolicyRepositoryEx.findOneByClinic_IdAndActiveIsTrue(clinicId).map(SetupMapperEx::from).orElse(null),
            clinicMemberRepositoryEx
                .findByClinic_IdAndRoleInOrderByIdAsc(clinicId, List.of(MemberRole.OWNER, MemberRole.DOCTOR, MemberRole.RECEPTIONIST))
                .stream()
                .map(SetupMapperEx::from)
                .toList(),
            serviceItemRepositoryEx.findByClinic_IdOrderByIdAsc(clinicId).stream().map(SetupMapperEx::from).toList(),
            shiftTemplateRepositoryEx.findByClinic_IdOrderByWeekdayAscStartTimeAsc(clinicId).stream().map(SetupMapperEx::from).toList(),
            compensationRepositoryEx
                .findByClinic_IdOrderByDoctorMember_IdAscEffectiveFromDesc(clinicId)
                .stream()
                .map(SetupMapperEx::from)
                .toList()
        );
    }
}
