package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.ClinicAuditServiceEx;
import com.remotiex.clinicos.service.ex.dto.AuditEntryDtoEx;
import java.util.List;
import org.springframework.web.bind.annotation.*;

/** The owner's log of changes, newest first. */
@RestController
@RequestMapping("/api/ex/clinics/{clinicId}/audit")
public class ClinicAuditResourceEx {

    private final ClinicAuditServiceEx audit;

    public ClinicAuditResourceEx(ClinicAuditServiceEx audit) {
        this.audit = audit;
    }

    @GetMapping
    public AuditPage list(@PathVariable Long clinicId, @RequestParam(defaultValue = "0") int page) {
        var entries = audit.list(clinicId, Math.max(page, 0));
        return new AuditPage(entries.getContent(), entries.hasNext());
    }

    public record AuditPage(List<AuditEntryDtoEx> entries, boolean hasMore) {}
}
