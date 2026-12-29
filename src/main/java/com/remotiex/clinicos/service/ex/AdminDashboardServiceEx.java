package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.SubscriptionPlan;
import com.remotiex.clinicos.domain.enumeration.BillingInterval;
import com.remotiex.clinicos.domain.enumeration.SubscriptionStatus;
import com.remotiex.clinicos.repository.ex.AdminDashboardRepositoryEx;
import com.remotiex.clinicos.repository.ex.AdminDashboardRepositoryEx.Bookings;
import com.remotiex.clinicos.repository.ex.AdminDashboardRepositoryEx.Failed;
import com.remotiex.clinicos.repository.ex.AdminDashboardRepositoryEx.NewClinics;
import com.remotiex.clinicos.repository.ex.AdminDashboardRepositoryEx.PlanCount;
import com.remotiex.clinicos.repository.ex.AdminDashboardRepositoryEx.Recorded;
import com.remotiex.clinicos.repository.ex.AdminDashboardRepositoryEx.Unpaid;
import com.remotiex.clinicos.service.ex.dto.AdminDashboardEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * How ClinicOS is doing, for management. Cross-tenant on purpose, guarded by {@code SecurityConfigurationEx}. Only
 * totals over all clinics.
 */
@Service
@Transactional(readOnly = true)
public class AdminDashboardServiceEx {

    static final int WEEKS = 12;
    /** With fewer clinics, the total that they recorded would say what one of them takes. */
    static final int MIN_CLINICS_FOR_TOTAL = 3;

    private static final int MAX_DAYS = 92;
    private static final Duration KEPT = Duration.ofMinutes(1);
    private static final BigDecimal MONTHS_IN_YEAR = new BigDecimal("12");

    private final AdminDashboardRepositoryEx figures;
    private final ClinicClockEx clock;
    /** By number of days, so never more than {@link #MAX_DAYS} entries. */
    private final Map<Integer, AdminDashboardEx> recent = new ConcurrentHashMap<>();

    public AdminDashboardServiceEx(AdminDashboardRepositoryEx figures, ClinicClockEx clock) {
        this.figures = figures;
        this.clock = clock;
    }

    /** Up to a minute old, so that reloading the page doesn't count everything again. */
    public AdminDashboardEx recent(int days) {
        requireValid(days);
        return recent.compute(days, (key, last) ->
            last != null && last.to().equals(clock.today()) && last.at().plus(KEPT).isAfter(Instant.now()) ? last : count(days)
        );
    }

    /** The last {@code days}, today included. */
    public AdminDashboardEx count(int days) {
        requireValid(days);
        LocalDate today = clock.today();
        LocalDate first = today.minusDays(days - 1L);
        Instant from = clock.startOfDay(first);
        Instant to = clock.endOfDayExclusive(today);
        return new AdminDashboardEx(
            first,
            today,
            Instant.now(),
            growth(from, to),
            weeks(today),
            usage(first, today),
            revenue(from, to, today)
        );
    }

    private AdminDashboardEx.Growth growth(Instant from, Instant to) {
        NewClinics created = figures.newClinics(from, to);
        return new AdminDashboardEx.Growth(
            figures.count(),
            created.getCreated(),
            created.getReady(),
            created.getBooked(),
            figures.activeClinics(from, to)
        );
    }

    /** Oldest first. */
    private List<AdminDashboardEx.Week> weeks(LocalDate today) {
        return IntStream.range(0, WEEKS)
            .mapToObj(i -> today.minusWeeks(WEEKS - 1L - i))
            .map(last -> {
                LocalDate first = last.minusDays(6);
                return new AdminDashboardEx.Week(
                    first,
                    last,
                    figures.activeClinics(clock.startOfDay(first), clock.endOfDayExclusive(last))
                );
            })
            .toList();
    }

    private AdminDashboardEx.Usage usage(LocalDate first, LocalDate last) {
        Bookings bookings = figures.bookings(first, last);
        Recorded recorded = figures.recorded(clock.startOfDay(first), clock.endOfDayExclusive(last));
        boolean tooFew = recorded.getClinics() > 0 && recorded.getClinics() < MIN_CLINICS_FOR_TOTAL;
        return new AdminDashboardEx.Usage(
            bookings.getBookings(),
            bookings.getVisits(),
            bookings.getNoShows(),
            bookings.getPaidVisits(),
            tooFew ? null : recorded.getAmount()
        );
    }

    private AdminDashboardEx.Revenue revenue(Instant from, Instant to, LocalDate today) {
        List<AdminDashboardEx.Plan> plans = plans();
        Unpaid unpaid = figures.unpaid(today);
        Failed failed = figures.failedPayments(from, to);
        return new AdminDashboardEx.Revenue(
            plans.stream().map(AdminDashboardEx.Plan::monthly).reduce(BigDecimal.ZERO, BigDecimal::add),
            figures.received(from, to),
            unpaid.getAmount(),
            unpaid.getClinics(),
            figures.trialsStarted(from, to),
            figures.trialsConverted(from, to),
            failed.getPayments(),
            failed.getClinics(),
            figures.cancelled(from, to),
            plans
        );
    }

    /** Public plans by price, then all custom plans as one. */
    private List<AdminDashboardEx.Plan> plans() {
        return figures
            .planCounts()
            .stream()
            .collect(Collectors.groupingBy(c -> isPublic(c.getPlan()) ? c.getPlan().getId() : -1L))
            .values()
            .stream()
            .sorted(
                Comparator.comparing((List<PlanCount> plan) -> !isPublic(plan.getFirst().getPlan())).thenComparing(plan ->
                    plan.getFirst().getPlan().getPrice()
                )
            )
            .map(AdminDashboardServiceEx::toPlan)
            .toList();
    }

    private static AdminDashboardEx.Plan toPlan(List<PlanCount> counts) {
        SubscriptionPlan plan = counts.getFirst().getPlan();
        return new AdminDashboardEx.Plan(
            isPublic(plan) ? plan.getNameAr() : null,
            isPublic(plan) ? plan.getNameEn() : null,
            clinics(counts, SubscriptionStatus.TRIALING),
            clinics(counts, SubscriptionStatus.ACTIVE),
            clinics(counts, SubscriptionStatus.COMPED),
            clinics(counts, SubscriptionStatus.PAST_DUE),
            clinics(counts, SubscriptionStatus.READ_ONLY),
            counts
                .stream()
                .filter(c -> c.getStatus() == SubscriptionStatus.ACTIVE)
                .map(AdminDashboardServiceEx::monthly)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
        );
    }

    private static long clinics(List<PlanCount> counts, SubscriptionStatus status) {
        return counts
            .stream()
            .filter(c -> c.getStatus() == status)
            .mapToLong(PlanCount::getClinics)
            .sum();
    }

    private static BigDecimal monthly(PlanCount count) {
        return count.getPlan().getBillingInterval() == BillingInterval.YEARLY
            ? count.getPrice().divide(MONTHS_IN_YEAR, 2, RoundingMode.HALF_UP)
            : count.getPrice();
    }

    private static boolean isPublic(SubscriptionPlan plan) {
        return Boolean.TRUE.equals(plan.getIsPublic());
    }

    private static void requireValid(int days) {
        if (days < 1 || days > MAX_DAYS) {
            throw new BadRequestAlertException("days must be between 1 and " + MAX_DAYS, "adminConsole", "invalidrange");
        }
    }
}
