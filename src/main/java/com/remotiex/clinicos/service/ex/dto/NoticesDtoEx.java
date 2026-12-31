package com.remotiex.clinicos.service.ex.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * What ClinicOS has to tell this person about this clinic.
 *
 * @param billing only for an owner, and null when nothing is due soon
 * @param notices from the ClinicOS team, newest first
 */
public record NoticesDtoEx(Billing billing, List<NoticeDtoEx> notices) {
    /**
     * @param day the day the trial or paid time ends or ended, except for PACKAGE_CHANGES
     */
    public record Billing(BillingReason reason, LocalDate day) {}

    /** Worked out from the subscription each time, so it disappears as soon as it no longer applies. */
    public enum BillingReason {
        TRIAL_ENDING,
        /** The trial or free time ends soon and no package is chosen. */
        CHOOSE_PACKAGE,
        /** It has ended, still without a package. */
        NO_PACKAGE,
        /** The package gets another version on {@code day}. */
        PACKAGE_CHANGES,
        /** The next period is invoiced, and no saved card will pay it. */
        PAYMENT_DUE,
        UNPAID,
        /** Unpaid, and the last charge of the saved card was declined. */
        CARD_DECLINED,
        /** Cancelled, with time left. */
        ENDING,
        /** Cancelled, and the time has run out. */
        ENDED,
    }
}
