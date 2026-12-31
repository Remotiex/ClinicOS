package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.repository.ex.SetupProgressRepositoryEx;
import com.remotiex.clinicos.repository.ex.SetupProgressRepositoryEx.SetupProgress;
import com.remotiex.clinicos.service.ex.dto.SetupProgressDtoEx;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Lets the owner go on with the setup where they left it, on any device. */
@Service
@Transactional(readOnly = true)
public class SetupProgressServiceEx {

    private final TenantContextEx tenant;
    private final SetupProgressRepositoryEx progress;

    public SetupProgressServiceEx(TenantContextEx tenant, SetupProgressRepositoryEx progress) {
        this.tenant = tenant;
        this.progress = progress;
    }

    public SetupProgressDtoEx get(Long clinicId) {
        ClinicMember owner = tenant.requireOwner(clinicId);
        SetupProgress p = progress.progressOf(clinicId);
        return new SetupProgressDtoEx(
            DoctorRulesEx.isDoctor(owner),
            p.getOtherDoctors(),
            p.getDoctors(),
            p.getPrices(),
            p.getPay(),
            p.getWorkingDays(),
            p.getReady(),
            p.getReceptionist(),
            p.getContact(),
            p.getPolicy(),
            p.getBooked(),
            p.getPaid()
        );
    }
}
