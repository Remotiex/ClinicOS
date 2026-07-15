package com.remotiex.clinicos.service.ex.dto;

/**
 * One copied staff row. {@code tempPassword} is only present for {@link Status#CREATED} — an
 * {@link Status#ATTACHED_EXISTING_USER} account already has one.
 */
public record CopyStaffRowEx(Long sourceMemberId, Long newMemberId, String fullName, String phone, Status status, String tempPassword) {
    public enum Status {
        CREATED,
        ATTACHED_EXISTING_USER,
    }
}
