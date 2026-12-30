package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.MemberStatus;
import com.remotiex.clinicos.repository.ClinicMemberRepository;
import com.remotiex.clinicos.repository.ex.ClinicMemberRepositoryEx;
import com.remotiex.clinicos.repository.ex.ClinicRepositoryEx;
import com.remotiex.clinicos.service.ex.dto.StaffDtoEx;
import com.remotiex.clinicos.service.ex.mapper.SetupMapperEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.AddStaffVM;
import com.remotiex.clinicos.web.rest.ex.vm.StaffStatusVM;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Owner-managed clinic staff (doctors &amp; receptionists). Each gets a login-capable account. */
@Service
@Transactional
public class StaffServiceEx {

    private static final List<MemberRole> STAFF_ROLES = List.of(MemberRole.DOCTOR, MemberRole.RECEPTIONIST);

    private final TenantContextEx tenant;
    private final AccountProvisioningServiceEx accountProvisioning;
    private final ClinicRepositoryEx clinicRepositoryEx;
    private final ClinicMemberRepository clinicMemberRepository;
    private final ClinicMemberRepositoryEx clinicMemberRepositoryEx;
    private final SubscriptionServiceEx subscriptions;
    private final CompensationServiceEx compensation;

    public StaffServiceEx(
        TenantContextEx tenant,
        AccountProvisioningServiceEx accountProvisioning,
        ClinicRepositoryEx clinicRepositoryEx,
        ClinicMemberRepository clinicMemberRepository,
        ClinicMemberRepositoryEx clinicMemberRepositoryEx,
        SubscriptionServiceEx subscriptions,
        CompensationServiceEx compensation
    ) {
        this.subscriptions = subscriptions;
        this.compensation = compensation;
        this.tenant = tenant;
        this.accountProvisioning = accountProvisioning;
        this.clinicRepositoryEx = clinicRepositoryEx;
        this.clinicMemberRepository = clinicMemberRepository;
        this.clinicMemberRepositoryEx = clinicMemberRepositoryEx;
    }

    public StaffDtoEx addStaff(Long clinicId, AddStaffVM vm) {
        tenant.requireOwner(clinicId);
        if (!STAFF_ROLES.contains(vm.getRole())) {
            throw new BadRequestAlertException("Only DOCTOR or RECEPTIONIST can be added as staff", "staff", "invalidrole");
        }
        Clinic clinic = clinicRepositoryEx
            .findById(clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Clinic not found"));

        subscriptions.requireRoomFor(clinicId, vm.getRole());
        UserProfile profile = accountProvisioning.provision(vm.getFullName(), vm.getPhone(), vm.getPassword());
        ClinicMember member = new ClinicMember().role(vm.getRole()).status(MemberStatus.ACTIVE).clinic(clinic).userProfile(profile);
        clinicMemberRepository.save(member);
        return toDto(member);
    }

    @Transactional(readOnly = true)
    public List<StaffDtoEx> listStaff(Long clinicId) {
        tenant.requireOwner(clinicId);
        return clinicMemberRepositoryEx
            .findByClinic_IdAndRoleInOrderByIdAsc(clinicId, STAFF_ROLES)
            .stream()
            .map(StaffServiceEx::toDto)
            .toList();
    }

    public StaffDtoEx setStatus(Long clinicId, Long memberId, StaffStatusVM vm) {
        tenant.requireOwner(clinicId);
        ClinicMember member = clinicMemberRepositoryEx
            .findOneByIdAndClinic_Id(memberId, clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Staff member not found"));
        if (member.getRole() == MemberRole.OWNER) {
            throw new BadRequestAlertException("Owner status cannot be changed here", "staff", "cannotchangeowner");
        }
        if (vm.getStatus() == MemberStatus.ACTIVE && member.getStatus() != MemberStatus.ACTIVE) {
            subscriptions.requireRoomFor(clinicId, member.getRole());
        }
        if (member.getStatus() != vm.getStatus()) {
            compensation.onStatusChange(member, vm.getStatus());
        }
        member.setStatus(vm.getStatus());
        clinicMemberRepository.save(member);
        return toDto(member);
    }

    private static StaffDtoEx toDto(ClinicMember m) {
        return SetupMapperEx.from(m);
    }
}
