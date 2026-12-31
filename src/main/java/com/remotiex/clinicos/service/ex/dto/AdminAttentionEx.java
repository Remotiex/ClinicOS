package com.remotiex.clinicos.service.ex.dto;

import java.time.LocalDate;

/**
 * Something the ClinicOS team should look at in one clinic. {@code since} is the clinic's creation day, its last
 * activity (null when there was none), the day an unpaid
 * subscription's cover ended, the oldest payment through Paymob to look at, the oldest open complaint or the latest cash difference, by {@code kind}.
 */
public record AdminAttentionEx(Kind kind, Long clinicId, String clinicName, long count, LocalDate since) {
    public enum Kind {
        /** Paymob took money that pays for nothing. */
        REFUND_NEEDED,
        /** Paymob never said whether a saved card was charged. */
        CHARGE_UNCONFIRMED,
        SUBSCRIPTION_UNPAID,
        OPEN_COMPLAINTS,
        CASH_DIFFERENCE,
        IDLE,
        SETUP_UNFINISHED,
    }
}
