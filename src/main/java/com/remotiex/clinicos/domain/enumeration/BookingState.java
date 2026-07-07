package com.remotiex.clinicos.domain.enumeration;

/**
 * The BookingState enumeration.
 */
public enum BookingState {
    PENDING_PAYMENT,
    PENDING_APPROVAL,
    CONFIRMED,
    CHECKED_IN,
    IN_ROOM,
    SERVED,
    DONE,
    NO_SHOW,
    CANCELLED_PATIENT,
    CANCELLED_CLINIC,
    REJECTED,
    EXPIRED,
}
