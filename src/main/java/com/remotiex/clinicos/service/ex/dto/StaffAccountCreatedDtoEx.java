package com.remotiex.clinicos.service.ex.dto;

/** The temporary password is stored only as a hash, so this answer is the one chance to read it. */
public record StaffAccountCreatedDtoEx(String login, StaffRoleEx role, String temporaryPassword) {
    /** Keeps the password out of logs: a record prints its fields. */
    @Override
    public String toString() {
        return "StaffAccountCreatedDtoEx[login=" + login + ", role=" + role + "]";
    }
}
