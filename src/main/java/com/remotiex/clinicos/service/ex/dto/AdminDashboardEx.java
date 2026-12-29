package com.remotiex.clinicos.service.ex.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** All clinics together, over the days {@code from} to {@code to}. Names no clinic and no patient. */
public record AdminDashboardEx(LocalDate from, LocalDate to, Instant at, Growth growth, List<Week> weeks, Usage usage, Revenue revenue) {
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
     * @param monthly what paying clinics pay a month now, before VAT
     * @param received in the period, with VAT, without payments that were refunded in full
     * @param unpaid renewals that are due now, with VAT, of clinics that have paid before
     * @param converted clinics whose first payment was in the period and followed a trial
     * @param failedPayments online payments and renewals that were declined
     * @param cancelled clinics that cancelled in the period and haven't resumed
     */
    public record Revenue(
        BigDecimal monthly,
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

    /** Clinics on a plan now, by status. The names are null for all custom plans together. */
    public record Plan(
        String nameAr,
        String nameEn,
        long trialing,
        long active,
        long comped,
        long pastDue,
        long readOnly,
        BigDecimal monthly
    ) {}
}
