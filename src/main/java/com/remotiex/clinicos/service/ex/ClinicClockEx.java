package com.remotiex.clinicos.service.ex;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * The clinic's wall clock. <b>Every day-boundary in the system must come from here.</b>
 *
 * <p><b>Why this exists.</b> Day-close and settlement bucket money by DATE, but ledger entries are
 * stored as UTC {@link Instant}s. Cairo is UTC+2/+3, so computing a day's window in UTC put cash taken
 * between 00:00 and 03:00 Cairo into the <i>previous</i> day — producing phantom discrepancies in both
 * days, permanently (a day closes only once), and pushing a payment made at 01:00 on the 1st into the
 * <i>previous month's</i> settlement. That directly attacks the drawer reconciliation and the
 * settlement number the pilot exists to prove.
 *
 * <p><b>Scope.</b> Egypt-only pilot ⇒ one app-wide zone, configurable via {@code clinicos.timezone}
 * (default {@code Africa/Cairo}). When a clinic outside Cairo appears, give {@code Clinic} a
 * {@code timezone} column and resolve it here — <b>every caller already goes through this class</b>, so
 * nothing else changes.
 *
 * <p>{@code atStartOfDay(zone)} is DST-correct: it resolves gaps/overlaps rather than blindly adding an
 * offset.
 */
@Component
public class ClinicClockEx {

    private final ZoneId zone;

    public ClinicClockEx(@Value("${clinicos.timezone:Africa/Cairo}") String timezone) {
        this.zone = ZoneId.of(timezone);
    }

    public ZoneId zone() {
        return zone;
    }

    /** Today, as the clinic sees it — not as the server's TZ sees it. */
    public LocalDate today() {
        return LocalDate.now(zone);
    }

    /** Inclusive start of a clinic-local day, as a UTC instant (ledger entries are stored in UTC). */
    public Instant startOfDay(LocalDate date) {
        return date.atStartOfDay(zone).toInstant();
    }

    /** Exclusive end of a clinic-local day — i.e. the start of the next day. Use as {@code < toAt}. */
    public Instant endOfDayExclusive(LocalDate date) {
        return date.plusDays(1).atStartOfDay(zone).toInstant();
    }
}
