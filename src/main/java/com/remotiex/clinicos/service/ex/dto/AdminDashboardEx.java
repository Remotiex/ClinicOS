package com.remotiex.clinicos.service.ex.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** All clinics together, over the days {@code from} to {@code to}. Names no clinic and no patient. */
public record AdminDashboardEx(
    LocalDate from,
    LocalDate to,
    Instant at,
    Growth growth,
    List<Week> weeks,
    Usage usage,
    Revenue revenue,
    Recurring recurring
) {
    /**
     * @param created clinics that signed up in the period; {@code ready} and {@code booked} are those of them that have
     *     since finished setup and taken a booking
     * @param active clinics where anything happened to a booking in the period
     */
    public record Growth(long total, long created, long ready, long booked, long active) {}

    /** Seven days, the last week ending today. */
    public record Week(LocalDate from, LocalDate to, long activeClinics) {}

    /**
     * Bookings count on the day of the visit.
     *
     * @param visits finished visits; {@code paidVisits} are those with a payment recorded
     * @param recorded what clinics recorded from patients, after corrections. Null while so few clinics recorded
     *     anything that it would give away what one of them takes
     */
    public record Usage(long bookings, long visits, long noShows, long paidVisits, BigDecimal recorded) {}

    /**
     * What clinics pay ClinicOS.
     *
     * @param received in the period, with VAT, without payments that were refunded in full
     * @param unpaid renewals that are due now, with VAT, of clinics that have paid before
     * @param converted clinics whose first payment was in the period and followed a trial
     * @param failedPayments online payments and renewals that were declined
     * @param cancelled clinics that cancelled in the period and haven't resumed
     */
    public record Revenue(
        BigDecimal received,
        BigDecimal unpaid,
        long unpaidClinics,
        long trialsStarted,
        long converted,
        long failedPayments,
        long failedClinics,
        long cancelled,
        List<Plan> plans
    ) {}

    /**
     * Subscriptions as a steady income, before VAT. A clinic counts from its first payment until it becomes read-only or
     * gets a free period, so also while a renewal is late, within the days of grace.
     *
     * @param monthly what customers pay a month now (MRR); a yearly price counts as one twelfth
     * @param annual the same for a year (ARR)
     * @param customers clinics that count now
     * @param average monthly divided by customers, null without any
     * @param period what changed in the period; {@code months} are calendar months, oldest first, up to today
     */
    public record Recurring(
        BigDecimal monthly,
        BigDecimal annual,
        long customers,
        BigDecimal average,
        Change period,
        List<Change> months
    ) {}

    /**
     * Amounts are a month's income. Start + added + upgraded - downgraded - lost = end, apart from rounding.
     *
     * @param startCustomers clinics that counted when it began; {@code lostCustomers} are those of them that no longer
     *     did when it ended. A clinic that left and came back in between is not lost
     * @param added from clinics that didn't count when it began: new ones, and ones that came back
     */
    public record Change(
        LocalDate from,
        LocalDate to,
        long startCustomers,
        long lostCustomers,
        BigDecimal start,
        BigDecimal added,
        BigDecimal upgraded,
        BigDecimal downgraded,
        BigDecimal lost,
        BigDecimal end
    ) {}

    /** Clinics on a package now, by status. The names are only there for a public one. */
    public record Plan(
        Kind kind,
        String nameAr,
        String nameEn,
        long trialing,
        long active,
        long comped,
        long pastDue,
        long readOnly,
        BigDecimal monthly
    ) {
        public enum Kind {
            PUBLIC,
            /** All plans agreed with one clinic, together. */
            CUSTOM,
            /** Still trying, or out of time without having chosen. */
            NOT_CHOSEN,
        }
    }
}
