package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.SubscriptionPlanVersion;
import com.remotiex.clinicos.domain.enumeration.SubscriptionStatus;
import com.remotiex.clinicos.repository.ex.AdminDashboardRepositoryEx;
import com.remotiex.clinicos.repository.ex.AdminDashboardRepositoryEx.Bookings;
import com.remotiex.clinicos.repository.ex.AdminDashboardRepositoryEx.Failed;
import com.remotiex.clinicos.repository.ex.AdminDashboardRepositoryEx.NewClinics;
import com.remotiex.clinicos.repository.ex.AdminDashboardRepositoryEx.PlanCount;
import com.remotiex.clinicos.repository.ex.AdminDashboardRepositoryEx.Recorded;
import com.remotiex.clinicos.repository.ex.AdminDashboardRepositoryEx.Unpaid;
import com.remotiex.clinicos.repository.ex.AdminDashboardRepositoryEx.Worth;
import com.remotiex.clinicos.service.ex.dto.AdminDashboardEx;
import com.remotiex.clinicos.service.ex.dto.AdminDashboardEx.Plan.Kind;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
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
    static final int MONTHS = 12;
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
            revenue(from, to, today),
            recurring(first, today)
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

    private AdminDashboardEx.Recurring recurring(LocalDate first, LocalDate today) {
        Map<Long, BigDecimal> now = worth(today.plusDays(1));
        BigDecimal annual = total(now.values().stream());
        List<AdminDashboardEx.Change> months = new ArrayList<>();
        LocalDate month = today.withDayOfMonth(1).minusMonths(MONTHS - 1L);
        Map<Long, BigDecimal> start = worth(month);
        while (!month.isAfter(today)) {
            LocalDate next = month.plusMonths(1);
            boolean current = next.isAfter(today);
            Map<Long, BigDecimal> end = current ? now : worth(next);
            months.add(change(month, current ? today : next.minusDays(1), start, end));
            month = next;
            start = end;
        }
        return new AdminDashboardEx.Recurring(
            monthly(annual),
            annual,
            now.size(),
            now.isEmpty() ? null : annual.divide(MONTHS_IN_YEAR.multiply(BigDecimal.valueOf(now.size())), 2, RoundingMode.HALF_UP),
            change(first, today, worth(first), now),
            months
        );
    }

    /** What each customer paid us a year when this day began. */
    private Map<Long, BigDecimal> worth(LocalDate day) {
        return figures
            .worthBefore(clock.startOfDay(day))
            .stream()
            .collect(Collectors.toMap(Worth::getSubscriptionId, Worth::getAnnualRevenue));
    }

    private static AdminDashboardEx.Change change(LocalDate from, LocalDate to, Map<Long, BigDecimal> start, Map<Long, BigDecimal> end) {
        List<BigDecimal> stayed = start
            .entrySet()
            .stream()
            .filter(e -> end.containsKey(e.getKey()))
            .map(e -> end.get(e.getKey()).subtract(e.getValue()))
            .toList();
        List<BigDecimal> lost = without(start, end);
        return new AdminDashboardEx.Change(
            from,
            to,
            start.size(),
            lost.size(),
            monthly(total(start.values().stream())),
            monthly(total(without(end, start).stream())),
            monthly(total(stayed.stream().filter(d -> d.signum() > 0))),
            monthly(total(stayed.stream().filter(d -> d.signum() < 0)).negate()),
            monthly(total(lost.stream())),
            monthly(total(end.values().stream()))
        );
    }

    /** The amounts of the clinics that are in the first but not in the second. */
    private static List<BigDecimal> without(Map<Long, BigDecimal> these, Map<Long, BigDecimal> those) {
        return these
            .entrySet()
            .stream()
            .filter(e -> !those.containsKey(e.getKey()))
            .map(Map.Entry::getValue)
            .toList();
    }

    private static BigDecimal total(Stream<BigDecimal> amounts) {
        return amounts.reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static BigDecimal monthly(BigDecimal annual) {
        return annual.divide(MONTHS_IN_YEAR, 2, RoundingMode.HALF_UP);
    }

    /** Public packages by price with all their versions, then all custom plans as one, then clinics that haven't chosen. */
    private List<AdminDashboardEx.Plan> plans() {
        return figures
            .planCounts()
            .stream()
            .collect(Collectors.groupingBy(AdminDashboardServiceEx::group))
            .values()
            .stream()
            .sorted(
                Comparator.comparing((List<PlanCount> plan) -> kind(plan.getFirst().getVersion())).thenComparing(plan ->
                    kind(plan.getFirst().getVersion()) == Kind.PUBLIC ? newest(plan).getPrice() : BigDecimal.ZERO
                )
            )
            .map(AdminDashboardServiceEx::toPlan)
            .toList();
    }

    private static String group(PlanCount count) {
        Kind kind = kind(count.getVersion());
        return kind == Kind.PUBLIC ? "PUBLIC" + count.getVersion().getPlan().getId() : kind.name();
    }

    private static Kind kind(SubscriptionPlanVersion version) {
        if (version == null) {
            return Kind.NOT_CHOSEN;
        }
        return Boolean.TRUE.equals(version.getPlan().getIsPublic()) ? Kind.PUBLIC : Kind.CUSTOM;
    }

    private static SubscriptionPlanVersion newest(List<PlanCount> counts) {
        return counts.stream().map(PlanCount::getVersion).max(Comparator.comparing(SubscriptionPlanVersion::getVersionNo)).orElseThrow();
    }

    private static AdminDashboardEx.Plan toPlan(List<PlanCount> counts) {
        Kind kind = kind(counts.getFirst().getVersion());
        return new AdminDashboardEx.Plan(
            kind,
            kind == Kind.PUBLIC ? newest(counts).getNameAr() : null,
            kind == Kind.PUBLIC ? newest(counts).getNameEn() : null,
            clinics(counts, SubscriptionStatus.TRIALING),
            clinics(counts, SubscriptionStatus.ACTIVE),
            clinics(counts, SubscriptionStatus.COMPED),
            clinics(counts, SubscriptionStatus.PAST_DUE),
            clinics(counts, SubscriptionStatus.READ_ONLY),
            monthly(total(counts.stream().map(PlanCount::getAnnualRevenue)))
        );
    }

    private static long clinics(List<PlanCount> counts, SubscriptionStatus status) {
        return counts
            .stream()
            .filter(c -> c.getStatus() == status)
            .mapToLong(PlanCount::getClinics)
            .sum();
    }

    private static void requireValid(int days) {
        if (days < 1 || days > MAX_DAYS) {
            throw new BadRequestAlertException("days must be between 1 and " + MAX_DAYS, "adminConsole", "invalidrange");
        }
    }
}
