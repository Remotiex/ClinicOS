package com.remotiex.clinicos.service.ex.dto;

import java.time.Instant;

/**
 * One change in the clinic, for its owner.
 *
 * @param actor null when ClinicOS did it: its team, or by itself
 * @param before like {@code after}: {@code name=value} pairs separated by {@code "; "}, or null
 */
public record AuditEntryDtoEx(Long id, Instant at, String actor, String entity, String action, String before, String after) {}
