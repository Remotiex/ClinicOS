package com.remotiex.clinicos.service.ex.dto;

/** Filters of the ClinicOS team's clinics list. {@code IDLE}: set up, but nothing booked or changed lately. */
public enum AdminClinicFilterEx {
    ALL,
    READY,
    SETUP_UNFINISHED,
    IDLE,
}
