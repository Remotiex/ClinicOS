package com.remotiex.clinicos.service.ex.dto;

/** @param newestVersion null when nobody set one */
public record AppVersionDtoEx(Status status, String newestVersion) {
    /** UPDATE_REQUIRED: this version can't be used any more. UPDATE_AVAILABLE: a newer one is out. */
    public enum Status {
        CURRENT,
        UPDATE_AVAILABLE,
        UPDATE_REQUIRED,
    }
}
