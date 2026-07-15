package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.ClinicPolicy;
import com.remotiex.clinicos.domain.CompensationAgreement;
import com.remotiex.clinicos.domain.ServiceItem;
import com.remotiex.clinicos.domain.ShiftTemplate;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.MemberStatus;
import com.remotiex.clinicos.repository.ClinicMemberRepository;
import com.remotiex.clinicos.repository.ex.ClinicMemberRepositoryEx;
import com.remotiex.clinicos.repository.ex.ClinicPolicyRepositoryEx;
import com.remotiex.clinicos.repository.ex.ClinicRepositoryEx;
import com.remotiex.clinicos.repository.ex.CompensationAgreementRepositoryEx;
import com.remotiex.clinicos.repository.ex.ServiceItemRepositoryEx;
import com.remotiex.clinicos.repository.ex.ShiftTemplateRepositoryEx;
import com.remotiex.clinicos.repository.search.ClinicMemberSearchRepository;
import com.remotiex.clinicos.repository.search.ClinicPolicySearchRepository;
import com.remotiex.clinicos.repository.search.ClinicSearchRepository;
import com.remotiex.clinicos.repository.search.CompensationAgreementSearchRepository;
import com.remotiex.clinicos.repository.search.ServiceItemSearchRepository;
import com.remotiex.clinicos.repository.search.ShiftTemplateSearchRepository;
import com.remotiex.clinicos.service.ex.dto.CopyClinicResultEx;
import com.remotiex.clinicos.service.ex.dto.CopyCountResultEx;
import com.remotiex.clinicos.service.ex.dto.CopySectionResultEx;
import com.remotiex.clinicos.service.ex.dto.CopyStaffRowEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.CopyClinicVM;
import com.remotiex.clinicos.web.rest.ex.vm.CopyClinicVM.Section;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Owner self-service clinic templating: seed a freshly created clinic from an existing one the same
 * owner already runs (branch onboarding). Both clinics must be OWNED by the caller — this crosses a
 * tenant boundary by design, so unlike every other {@code Ex} service it authorizes against TWO
 * clinics, not one. See {@code clinic-multitenancy}.
 *
 * <p>Each section is copied only into an EMPTY target section (409 otherwise) so a retried/duplicate
 * request can't double-insert rows — this endpoint is meant for a brand-new clinic, not a merge.
 * Sections run in a fixed dependency order regardless of the order requested: STAFF must exist before
 * SERVICES/SHIFTS/COMPENSATION can remap their {@code doctorMemberId}.
 */
@Service
@Transactional
public class ClinicCopyServiceEx {

    private static final List<MemberRole> STAFF_ROLES = List.of(MemberRole.DOCTOR, MemberRole.RECEPTIONIST);

    private final TenantContextEx tenant;
    private final ClinicClockEx clinicClock;
    private final ClinicRepositoryEx clinicRepositoryEx;
    private final ClinicSearchRepository clinicSearchRepository;
    private final ClinicPolicyRepositoryEx clinicPolicyRepositoryEx;
    private final ClinicPolicySearchRepository clinicPolicySearchRepository;
    private final ClinicMemberRepository clinicMemberRepository;
    private final ClinicMemberRepositoryEx clinicMemberRepositoryEx;
    private final ClinicMemberSearchRepository clinicMemberSearchRepository;
    private final ServiceItemRepositoryEx serviceItemRepositoryEx;
    private final ServiceItemSearchRepository serviceItemSearchRepository;
    private final ShiftTemplateRepositoryEx shiftTemplateRepositoryEx;
    private final ShiftTemplateSearchRepository shiftTemplateSearchRepository;
    private final CompensationAgreementRepositoryEx compensationRepositoryEx;
    private final CompensationAgreementSearchRepository compensationSearchRepository;
    private final AccountProvisioningServiceEx accountProvisioning;
    private final AuditLogRecorderEx auditLog;
    private final AfterCommitExecutorEx afterCommit;

    public ClinicCopyServiceEx(
        TenantContextEx tenant,
        ClinicClockEx clinicClock,
        ClinicRepositoryEx clinicRepositoryEx,
        ClinicSearchRepository clinicSearchRepository,
        ClinicPolicyRepositoryEx clinicPolicyRepositoryEx,
        ClinicPolicySearchRepository clinicPolicySearchRepository,
        ClinicMemberRepository clinicMemberRepository,
        ClinicMemberRepositoryEx clinicMemberRepositoryEx,
        ClinicMemberSearchRepository clinicMemberSearchRepository,
        ServiceItemRepositoryEx serviceItemRepositoryEx,
        ServiceItemSearchRepository serviceItemSearchRepository,
        ShiftTemplateRepositoryEx shiftTemplateRepositoryEx,
        ShiftTemplateSearchRepository shiftTemplateSearchRepository,
        CompensationAgreementRepositoryEx compensationRepositoryEx,
        CompensationAgreementSearchRepository compensationSearchRepository,
        AccountProvisioningServiceEx accountProvisioning,
        AuditLogRecorderEx auditLog,
        AfterCommitExecutorEx afterCommit
    ) {
        this.tenant = tenant;
        this.clinicClock = clinicClock;
        this.clinicRepositoryEx = clinicRepositoryEx;
        this.clinicSearchRepository = clinicSearchRepository;
        this.clinicPolicyRepositoryEx = clinicPolicyRepositoryEx;
        this.clinicPolicySearchRepository = clinicPolicySearchRepository;
        this.clinicMemberRepository = clinicMemberRepository;
        this.clinicMemberRepositoryEx = clinicMemberRepositoryEx;
        this.clinicMemberSearchRepository = clinicMemberSearchRepository;
        this.serviceItemRepositoryEx = serviceItemRepositoryEx;
        this.serviceItemSearchRepository = serviceItemSearchRepository;
        this.shiftTemplateRepositoryEx = shiftTemplateRepositoryEx;
        this.shiftTemplateSearchRepository = shiftTemplateSearchRepository;
        this.compensationRepositoryEx = compensationRepositoryEx;
        this.compensationSearchRepository = compensationSearchRepository;
        this.accountProvisioning = accountProvisioning;
        this.auditLog = auditLog;
        this.afterCommit = afterCommit;
    }

    public CopyClinicResultEx copy(Long targetClinicId, Long sourceClinicId, CopyClinicVM vm) {
        if (targetClinicId.equals(sourceClinicId)) {
            throw new BadRequestAlertException("Cannot copy a clinic into itself", "clinicCopy", "samesource");
        }
        // Both sides must be owned by the caller: this is the only Ex endpoint that legitimately
        // crosses a tenant boundary, and only because the SAME owner vouches for both clinics.
        tenant.requireOwner(sourceClinicId);
        tenant.requireOwner(targetClinicId);

        Clinic source = loadClinic(sourceClinicId);
        Clinic target = loadClinic(targetClinicId);

        Set<Section> sections = vm.getSections() == null || vm.getSections().isEmpty() ? EnumSet.allOf(Section.class) : vm.getSections();

        CopySectionResultEx detailsResult = null;
        CopySectionResultEx policyResult = null;
        List<CopyStaffRowEx> staffRows = List.of();
        CopyCountResultEx servicesResult = null;
        CopyCountResultEx shiftsResult = null;
        CopyCountResultEx compensationResult = null;

        // old (source) doctorMemberId -> new (target) ClinicMember; feeds SERVICES/SHIFTS/COMPENSATION.
        Map<Long, ClinicMember> doctorRemap = new HashMap<>();

        // Fixed order: STAFF before anything keyed by doctorMemberId, irrespective of request order.
        if (sections.contains(Section.DETAILS)) {
            detailsResult = copyDetails(target, source);
        }
        if (sections.contains(Section.POLICY)) {
            policyResult = copyPolicy(target, source);
        }
        if (sections.contains(Section.STAFF)) {
            staffRows = copyStaff(target, source, doctorRemap);
        }
        if (sections.contains(Section.SERVICES)) {
            servicesResult = copyServices(target, source, doctorRemap);
        }
        if (sections.contains(Section.SHIFTS)) {
            shiftsResult = copyShifts(target, source, doctorRemap);
        }
        if (sections.contains(Section.COMPENSATION)) {
            compensationResult = copyCompensation(target, source, doctorRemap);
        }

        auditLog.record(
            target,
            tenant.currentProfile(),
            "Clinic",
            target.getId(),
            "COPY_FROM_CLINIC",
            null,
            "sourceClinicId=" + sourceClinicId + ";sections=" + sections
        );

        return new CopyClinicResultEx(detailsResult, policyResult, staffRows, servicesResult, shiftsResult, compensationResult);
    }

    /** Specialty/confirmation/queue policy only — never the target's own name/address/phone/whatsapp. */
    private CopySectionResultEx copyDetails(Clinic target, Clinic source) {
        target
            .specialty(source.getSpecialty())
            .confirmationMode(source.getConfirmationMode())
            .queuePolicy(source.getQueuePolicy())
            .firstVisitFeeScope(source.getFirstVisitFeeScope())
            .pendingTtlMinutes(source.getPendingTtlMinutes())
            .noShowAutoHours(source.getNoShowAutoHours());
        clinicRepositoryEx.save(target);
        afterCommit.run(() -> clinicSearchRepository.index(target));
        return new CopySectionResultEx(true);
    }

    private CopySectionResultEx copyPolicy(Clinic target, Clinic source) {
        if (clinicPolicyRepositoryEx.findOneByClinic_IdAndActiveIsTrue(target.getId()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Target clinic already has an active policy");
        }
        ClinicPolicy sourcePolicy = clinicPolicyRepositoryEx
            .findOneByClinic_IdAndActiveIsTrue(source.getId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Source clinic has no active policy"));

        ClinicPolicy copy = new ClinicPolicy().clinic(target).version(1).contentJson(sourcePolicy.getContentJson()).active(true);
        clinicPolicyRepositoryEx.save(copy);
        afterCommit.run(() -> clinicPolicySearchRepository.index(copy));
        return new CopySectionResultEx(true);
    }

    /** Only ACTIVE doctors/receptionists; OWNER is never copied — the target clinic already has one. */
    private List<CopyStaffRowEx> copyStaff(Clinic target, Clinic source, Map<Long, ClinicMember> doctorRemap) {
        if (clinicMemberRepositoryEx.existsByClinic_IdAndRoleIn(target.getId(), STAFF_ROLES)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Target clinic already has staff");
        }
        List<ClinicMember> sourceStaff = clinicMemberRepositoryEx
            .findByClinic_IdAndRoleInOrderByIdAsc(source.getId(), STAFF_ROLES)
            .stream()
            .filter(m -> m.getStatus() == MemberStatus.ACTIVE)
            .toList();

        List<CopyStaffRowEx> rows = new ArrayList<>();
        for (ClinicMember sourceMember : sourceStaff) {
            UserProfile sourceProfile = sourceMember.getUserProfile();
            AccountProvisioningServiceEx.ProvisionOrAttachResult result = accountProvisioning.provisionOrAttach(
                sourceProfile.getFullName(),
                sourceProfile.getPhone()
            );

            ClinicMember newMember = new ClinicMember()
                .role(sourceMember.getRole())
                .status(MemberStatus.ACTIVE)
                .clinic(target)
                .userProfile(result.profile());
            clinicMemberRepository.save(newMember);
            afterCommit.run(() -> clinicMemberSearchRepository.index(newMember));

            if (sourceMember.getRole() == MemberRole.DOCTOR) {
                doctorRemap.put(sourceMember.getId(), newMember);
            }

            rows.add(
                new CopyStaffRowEx(
                    sourceMember.getId(),
                    newMember.getId(),
                    result.profile().getFullName(),
                    result.profile().getPhone(),
                    result.created() ? CopyStaffRowEx.Status.CREATED : CopyStaffRowEx.Status.ATTACHED_EXISTING_USER,
                    result.tempPassword()
                )
            );
        }
        return rows;
    }

    private CopyCountResultEx copyServices(Clinic target, Clinic source, Map<Long, ClinicMember> doctorRemap) {
        if (serviceItemRepositoryEx.existsByClinic_Id(target.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Target clinic already has services");
        }
        int copied = 0;
        int skipped = 0;
        for (ServiceItem item : serviceItemRepositoryEx.findByClinic_IdOrderByIdAsc(source.getId())) {
            ClinicMember sourceDoctor = item.getDoctorMember();
            ClinicMember newDoctor = null;
            if (sourceDoctor != null) {
                newDoctor = doctorRemap.get(sourceDoctor.getId());
                if (newDoctor == null) {
                    skipped++;
                    continue;
                }
            }
            ServiceItem copy = new ServiceItem()
                .clinic(target)
                .doctorMember(newDoctor)
                .kind(item.getKind())
                .nameAr(item.getNameAr())
                .price(item.getPrice())
                .followupWindowDays(item.getFollowupWindowDays())
                .followupPrice(item.getFollowupPrice())
                .active(item.getActive());
            serviceItemRepositoryEx.save(copy);
            afterCommit.run(() -> serviceItemSearchRepository.index(copy));
            copied++;
        }
        return new CopyCountResultEx(copied, skipped);
    }

    private CopyCountResultEx copyShifts(Clinic target, Clinic source, Map<Long, ClinicMember> doctorRemap) {
        if (shiftTemplateRepositoryEx.existsByClinic_Id(target.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Target clinic already has shift templates");
        }
        int copied = 0;
        int skipped = 0;
        for (ShiftTemplate template : shiftTemplateRepositoryEx.findByClinic_IdOrderByWeekdayAscStartTimeAsc(source.getId())) {
            ClinicMember newDoctor = doctorRemap.get(template.getDoctorMember().getId());
            if (newDoctor == null) {
                skipped++;
                continue;
            }
            ShiftTemplate copy = new ShiftTemplate()
                .clinic(target)
                .doctorMember(newDoctor)
                .weekday(template.getWeekday())
                .startTime(template.getStartTime())
                .endTime(template.getEndTime())
                .capacity(template.getCapacity())
                .bookingMode(template.getBookingMode())
                .active(template.getActive());
            shiftTemplateRepositoryEx.save(copy);
            afterCommit.run(() -> shiftTemplateSearchRepository.index(copy));
            copied++;
        }
        return new CopyCountResultEx(copied, skipped);
    }

    /**
     * Copies each doctor's currently OPEN agreement only — not the full history, which belongs to the
     * source clinic's timeline, not the target's. The copy starts fresh as of today so it's immediately
     * the effective agreement for any visit recorded at the new clinic from here on.
     */
    private CopyCountResultEx copyCompensation(Clinic target, Clinic source, Map<Long, ClinicMember> doctorRemap) {
        if (compensationRepositoryEx.existsByClinic_Id(target.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Target clinic already has compensation agreements");
        }
        int copied = 0;
        int skipped = 0;
        for (CompensationAgreement agreement : compensationRepositoryEx.findByClinic_IdAndEffectiveToIsNull(source.getId())) {
            ClinicMember newDoctor = doctorRemap.get(agreement.getDoctorMember().getId());
            if (newDoctor == null) {
                skipped++;
                continue;
            }
            CompensationAgreement copy = new CompensationAgreement()
                .clinic(target)
                .doctorMember(newDoctor)
                .model(agreement.getModel())
                .paramsJson(agreement.getParamsJson())
                .collectionBy(agreement.getCollectionBy())
                .effectiveFrom(clinicClock.today())
                .effectiveTo(null);
            compensationRepositoryEx.save(copy);
            afterCommit.run(() -> compensationSearchRepository.index(copy));
            copied++;
        }
        return new CopyCountResultEx(copied, skipped);
    }

    private Clinic loadClinic(Long clinicId) {
        return clinicRepositoryEx
            .findById(clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Clinic not found"));
    }
}
