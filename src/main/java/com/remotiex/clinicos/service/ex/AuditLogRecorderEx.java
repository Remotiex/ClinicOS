package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.config.Constants;
import com.remotiex.clinicos.domain.AuditLog;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.repository.AuditLogRepository;
import com.remotiex.clinicos.security.SecurityUtils;
import java.time.Instant;
import org.springframework.stereotype.Component;

/**
 * NFR-06: every money-touching or config mutation is audit-logged (who, when, what changed).
 * "This is a trust product before it is a software product."
 */
@Component
public class AuditLogRecorderEx {

    private final AuditLogRepository auditLogRepository;

    public AuditLogRecorderEx(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    /** @param actor the clinic-side profile, or null for platform staff and jobs; the login is always recorded. */
    public void record(Clinic clinic, UserProfile actor, String entityName, Object entityId, String action, String before, String after) {
        AuditLog log = new AuditLog()
            .clinic(clinic)
            .actorUser(actor)
            .actorLogin(SecurityUtils.getCurrentUserLogin().orElse(Constants.SYSTEM))
            .entityName(entityName)
            .entityId(entityId != null ? String.valueOf(entityId) : null)
            .action(action)
            .beforeJson(before)
            .afterJson(after)
            .at(Instant.now());
        auditLogRepository.save(log);
    }
}
