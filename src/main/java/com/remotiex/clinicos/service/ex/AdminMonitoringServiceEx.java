package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.AuditLog;
import com.remotiex.clinicos.domain.DayClose;
import com.remotiex.clinicos.repository.ex.AdminConsoleRepositoryEx;
import com.remotiex.clinicos.repository.ex.AdminConsoleRepositoryEx.BookingDay;
import com.remotiex.clinicos.repository.ex.AdminConsoleRepositoryEx.ClinicIssue;
import com.remotiex.clinicos.repository.ex.AdminConsoleRepositoryEx.MessageCount;
import com.remotiex.clinicos.repository.ex.DayCloseRepositoryEx;
import com.remotiex.clinicos.service.ex.dto.AdminActivityDayEx;
import com.remotiex.clinicos.service.ex.dto.AdminAttentionEx;
import com.remotiex.clinicos.service.ex.dto.AdminAttentionEx.Kind;
import com.remotiex.clinicos.service.ex.dto.AdminAuditEntryEx;
import com.remotiex.clinicos.service.ex.dto.AdminMessageCountsEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * What the ClinicOS team watches: a clinic's activity and audit log, clinics that need a call, and messages.
 * Cross-tenant on purpose, guarded by {@code SecurityConfigurationEx}. Counts and dates only, no patient details.
 */
@Service
@Transactional(readOnly = true)
public class AdminMonitoringServiceEx {

    private static final int MAX_DAYS = 92;
    private static final int CASH_DIFFERENCE_DAYS = 7;
    private static final String REASON = "reason=";

    private final AdminConsoleRepositoryEx console;
    private final DayCloseRepositoryEx dayCloses;
    private final AdminClinicListServiceEx clinicList;
    private final ClinicClockEx clock;

    public AdminMonitoringServiceEx(
        AdminConsoleRepositoryEx console,
        DayCloseRepositoryEx dayCloses,
        AdminClinicListServiceEx clinicList,
        ClinicClockEx clock
    ) {
        this.console = console;
        this.dayCloses = dayCloses;
        this.clinicList = clinicList;
        this.clock = clock;
    }

    /** Every day of the last {@code days}, today first, including days on which nothing happened. */
    public List<AdminActivityDayEx> activity(Long clinicId, int days) {
        requireClinic(clinicId);
        LocalDate to = clock.today();
        LocalDate from = firstDay(days);
        Map<LocalDate, BookingDay> bookings = console
            .bookingsPerDay(clinicId, from, to)
            .stream()
            .collect(Collectors.toMap(BookingDay::getDay, Function.identity()));
        Map<LocalDate, Long> payments = console
            .paymentTimes(clinicId, clock.startOfDay(from), clock.endOfDayExclusive(to))
            .stream()
            .collect(Collectors.groupingBy(this::day, Collectors.counting()));
        Map<LocalDate, DayClose> closes = dayCloses
            .findByClinic_IdAndDateBetweenOrderByDateAsc(clinicId, from, to)
            .stream()
            .collect(Collectors.toMap(DayClose::getDate, Function.identity()));

        return Stream.iterate(to, date -> !date.isBefore(from), date -> date.minusDays(1))
            .map(date -> {
                BookingDay day = bookings.get(date);
                DayClose close = closes.get(date);
                return new AdminActivityDayEx(
                    date,
                    day != null ? day.getBookings() : 0,
                    day != null ? day.getVisits() : 0,
                    day != null ? day.getNoShows() : 0,
                    payments.getOrDefault(date, 0L),
                    close != null ? close.getDiscrepancy() : null
                );
            })
            .toList();
    }

    public Page<AdminAuditEntryEx> audit(Long clinicId, Pageable page) {
        requireClinic(clinicId);
        return console.auditOf(clinicId, page).map(AdminMonitoringServiceEx::toEntry);
    }

    /** Most urgent kind first, then the oldest. */
    public List<AdminAttentionEx> attention() {
        List<AdminAttentionEx> items = new ArrayList<>();
        console.refundsNeeded().forEach(i -> items.add(toItem(Kind.REFUND_NEEDED, i)));
        console
            .unconfirmedCharges(Instant.now().minus(PaymobServiceEx.MIN_GAP))
            .forEach(i -> items.add(toItem(Kind.CHARGE_UNCONFIRMED, i)));
        console
            .unpaidSubscriptions()
            .forEach(s -> items.add(new AdminAttentionEx(Kind.SUBSCRIPTION_UNPAID, s.getClinicId(), s.getClinicName(), 1, s.getDay())));
        console.openComplaints().forEach(i -> items.add(toItem(Kind.OPEN_COMPLAINTS, i)));
        console
            .cashDifferences(clock.today().minusDays(CASH_DIFFERENCE_DAYS))
            .forEach(d ->
                items.add(new AdminAttentionEx(Kind.CASH_DIFFERENCE, d.getClinicId(), d.getClinicName(), d.getTotal(), d.getDay()))
            );
        console.idle(clinicList.idleCutoff()).forEach(i -> items.add(toItem(Kind.IDLE, i)));
        console.setupUnfinished().forEach(i -> items.add(toItem(Kind.SETUP_UNFINISHED, i)));
        items.sort(
            Comparator.comparing(AdminAttentionEx::kind).thenComparing(
                AdminAttentionEx::since,
                Comparator.nullsFirst(Comparator.naturalOrder())
            )
        );
        return items;
    }

    /** Clinics with at least one message in the last {@code days}, the most messages first. */
    public List<AdminMessageCountsEx> messages(int days) {
        Map<Long, List<MessageCount>> byClinic = console
            .messageCounts(clock.startOfDay(firstDay(days)), clock.endOfDayExclusive(clock.today()))
            .stream()
            .collect(Collectors.groupingBy(MessageCount::getClinicId));
        return byClinic
            .values()
            .stream()
            .sorted(Comparator.comparingLong((List<MessageCount> c) -> c.stream().mapToLong(MessageCount::getTotal).sum()).reversed())
            .map(AdminMonitoringServiceEx::toCounts)
            .toList();
    }

    private static AdminMessageCountsEx toCounts(List<MessageCount> counts) {
        long waiting = 0;
        long sent = 0;
        long delivered = 0;
        long failed = 0;
        for (MessageCount count : counts) {
            switch (count.getStatus()) {
                case COMPOSED, QUEUED -> waiting += count.getTotal();
                case SENT -> sent += count.getTotal();
                case DELIVERED -> delivered += count.getTotal();
                case FAILED -> failed += count.getTotal();
            }
        }
        MessageCount any = counts.getFirst();
        return new AdminMessageCountsEx(any.getClinicId(), any.getClinicName(), waiting, sent, delivered, failed);
    }

    private static AdminAuditEntryEx toEntry(AuditLog log) {
        boolean byTeam = log.getActorUser() == null;
        String after = log.getAfterJson();
        int reasonAt = byTeam && after != null ? after.indexOf(REASON) : -1;
        return new AdminAuditEntryEx(
            log.getId(),
            log.getAt(),
            byTeam ? log.getActorLogin() : log.getActorUser().getFullName(),
            byTeam,
            log.getEntityName(),
            log.getEntityId(),
            log.getAction(),
            reasonAt >= 0 ? after.substring(reasonAt + REASON.length()) : null
        );
    }

    private AdminAttentionEx toItem(Kind kind, ClinicIssue issue) {
        LocalDate since = issue.getSince() != null ? day(issue.getSince()) : null;
        return new AdminAttentionEx(kind, issue.getClinicId(), issue.getClinicName(), issue.getTotal(), since);
    }

    private LocalDate firstDay(int days) {
        if (days < 1 || days > MAX_DAYS) {
            throw new BadRequestAlertException("days must be between 1 and " + MAX_DAYS, "adminConsole", "invalidrange");
        }
        return clock.today().minusDays(days - 1L);
    }

    private LocalDate day(Instant at) {
        return LocalDate.ofInstant(at, clock.zone());
    }

    private void requireClinic(Long clinicId) {
        if (!console.existsById(clinicId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Clinic not found");
        }
    }
}
