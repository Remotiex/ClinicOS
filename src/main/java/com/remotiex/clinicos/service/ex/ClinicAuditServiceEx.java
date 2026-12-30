package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.repository.ex.AdminConsoleRepositoryEx;
import com.remotiex.clinicos.service.ex.dto.AuditEntryDtoEx;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** NFR-06: the owner reads who changed what in their clinic. Nobody else in the clinic can. */
@Service
@Transactional(readOnly = true)
public class ClinicAuditServiceEx {

    private static final int PAGE_SIZE = 30;

    private final TenantContextEx tenant;
    private final AdminConsoleRepositoryEx console;

    public ClinicAuditServiceEx(TenantContextEx tenant, AdminConsoleRepositoryEx console) {
        this.tenant = tenant;
        this.console = console;
    }

    public Page<AuditEntryDtoEx> list(Long clinicId, int page) {
        tenant.requireOwner(clinicId);
        return console
            .auditOf(clinicId, PageRequest.of(page, PAGE_SIZE))
            .map(a ->
                new AuditEntryDtoEx(
                    a.getId(),
                    a.getAt(),
                    a.getActorUser() != null ? a.getActorUser().getFullName() : null,
                    a.getEntityName(),
                    a.getAction(),
                    a.getBeforeJson(),
                    a.getAfterJson()
                )
            );
    }
}
