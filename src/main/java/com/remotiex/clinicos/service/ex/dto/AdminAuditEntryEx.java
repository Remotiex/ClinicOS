package com.remotiex.clinicos.service.ex.dto;

import java.time.Instant;

/**
 * Who did what, without the recorded values: those can hold a patient's details. {@code byTeam} marks an action by
 * the ClinicOS team, and only then is the typed {@code reason} included.
 */
public record AdminAuditEntryEx(
    Long id,
    Instant at,
    String actor,
    boolean byTeam,
    String entityName,
    String entityId,
    String action,
    String reason
) {}
