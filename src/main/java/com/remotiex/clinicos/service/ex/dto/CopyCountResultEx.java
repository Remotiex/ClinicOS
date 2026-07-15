package com.remotiex.clinicos.service.ex.dto;

/**
 * Outcome of a multi-row, doctor-scoped section (SERVICES, SHIFTS, COMPENSATION).
 *
 * @param skipped rows whose {@code doctorMemberId} wasn't part of the copied STAFF (STAFF unchecked,
 *     or that source member was inactive / not a doctor). There is no partial-row failure mode here —
 *     the whole request is one transaction, so a genuine error fails the request instead of silently
 *     under-counting.
 */
public record CopyCountResultEx(int copied, int skipped) {}
