package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicPolicy;
import com.remotiex.clinicos.repository.ex.ClinicPolicyRepositoryEx;
import com.remotiex.clinicos.repository.ex.ClinicRepositoryEx;
import com.remotiex.clinicos.repository.search.ClinicPolicySearchRepository;
import com.remotiex.clinicos.repository.search.ClinicSearchRepository;
import com.remotiex.clinicos.service.ex.dto.ClinicPolicyDtoEx;
import com.remotiex.clinicos.service.ex.dto.ClinicSettingsDtoEx;
import com.remotiex.clinicos.service.ex.mapper.SetupMapperEx;
import com.remotiex.clinicos.web.rest.ex.vm.ClinicPolicyVM;
import com.remotiex.clinicos.web.rest.ex.vm.ClinicSettingsVM;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Owner-only clinic profile/config updates and versioned booking policy. Clinic-scoped. */
@Service
@Transactional
public class ClinicSettingsServiceEx {

    private final TenantContextEx tenant;
    private final ClinicRepositoryEx clinicRepositoryEx;
    private final ClinicPolicyRepositoryEx clinicPolicyRepositoryEx;
    private final ClinicSearchRepository clinicSearchRepository;
    private final ClinicPolicySearchRepository clinicPolicySearchRepository;
    private final AfterCommitExecutorEx afterCommit;

    public ClinicSettingsServiceEx(
        TenantContextEx tenant,
        ClinicRepositoryEx clinicRepositoryEx,
        ClinicPolicyRepositoryEx clinicPolicyRepositoryEx,
        ClinicSearchRepository clinicSearchRepository,
        ClinicPolicySearchRepository clinicPolicySearchRepository,
        AfterCommitExecutorEx afterCommit
    ) {
        this.tenant = tenant;
        this.clinicRepositoryEx = clinicRepositoryEx;
        this.clinicPolicyRepositoryEx = clinicPolicyRepositoryEx;
        this.clinicSearchRepository = clinicSearchRepository;
        this.clinicPolicySearchRepository = clinicPolicySearchRepository;
        this.afterCommit = afterCommit;
    }

    @Transactional(readOnly = true)
    public ClinicSettingsDtoEx getSettings(Long clinicId) {
        tenant.requireMember(clinicId);
        return toDto(loadClinic(clinicId));
    }

    public ClinicSettingsDtoEx updateSettings(Long clinicId, ClinicSettingsVM vm) {
        tenant.requireOwner(clinicId);
        Clinic clinic = loadClinic(clinicId);
        clinic
            .name(vm.getName())
            .specialty(vm.getSpecialty())
            .address(vm.getAddress())
            .phone(vm.getClinicPhone())
            .whatsappNumber(vm.getWhatsappNumber())
            .confirmationMode(vm.getConfirmationMode())
            .queuePolicy(vm.getQueuePolicy())
            .firstVisitFeeScope(vm.getFirstVisitFeeScope())
            .pendingTtlMinutes(vm.getPendingTtlMinutes())
            .noShowAutoHours(vm.getNoShowAutoHours());
        clinicRepositoryEx.save(clinic);
        afterCommit.run(() -> clinicSearchRepository.index(clinic));
        return toDto(clinic);
    }

    @Transactional(readOnly = true)
    public Optional<ClinicPolicyDtoEx> getActivePolicy(Long clinicId) {
        tenant.requireMember(clinicId);
        return clinicPolicyRepositoryEx.findOneByClinic_IdAndActiveIsTrue(clinicId).map(ClinicSettingsServiceEx::toDto);
    }

    /** Publish a new active policy version; the previous active version is retired (kept for audit). */
    public ClinicPolicyDtoEx publishPolicy(Long clinicId, ClinicPolicyVM vm) {
        tenant.requireOwner(clinicId);
        Clinic clinic = loadClinic(clinicId);

        int nextVersion = clinicPolicyRepositoryEx
            .findFirstByClinic_IdOrderByVersionDesc(clinicId)
            .map(p -> p.getVersion() + 1)
            .orElse(1);

        clinicPolicyRepositoryEx
            .findOneByClinic_IdAndActiveIsTrue(clinicId)
            .ifPresent(current -> {
                current.setActive(false);
                clinicPolicyRepositoryEx.save(current);
            });

        ClinicPolicy policy = new ClinicPolicy().clinic(clinic).version(nextVersion).contentJson(vm.getContentJson()).active(true);
        clinicPolicyRepositoryEx.save(policy);
        afterCommit.run(() -> clinicPolicySearchRepository.index(policy));
        return toDto(policy);
    }

    private Clinic loadClinic(Long clinicId) {
        return clinicRepositoryEx.findById(clinicId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Clinic not found"));
    }

    private static ClinicSettingsDtoEx toDto(Clinic c) {
        return SetupMapperEx.from(c);
    }

    private static ClinicPolicyDtoEx toDto(ClinicPolicy p) {
        return SetupMapperEx.from(p);
    }
}
