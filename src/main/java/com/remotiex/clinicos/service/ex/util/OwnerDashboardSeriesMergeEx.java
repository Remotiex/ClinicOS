package com.remotiex.clinicos.service.ex.util;

import com.remotiex.clinicos.service.ex.dto.OwnerDashboardDtoEx.DayPointDtoEx;
import com.remotiex.clinicos.service.ex.dto.OwnerDashboardDtoEx.DoctorSeriesDtoEx;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.function.Function;

/**
 * Pure helpers for the owner dashboard (F1) — no DB, no Spring, unit-testable in isolation.
 *
 * <p>{@link #merge} takes three independently-queried, sparse per-(doctor, date) result sets (visit
 * counts, gross collected, clinic share) and turns them into one dense, zero-filled daily series per
 * doctor, so the FE can plot a trend line with no gaps. The doctor set is the UNION of doctors
 * appearing in any of the three inputs — a doctor with zero activity all period is simply absent, not
 * shown as an all-zero row (avoids noise on a "per-doctor comparison").
 */
public final class OwnerDashboardSeriesMergeEx {

    private OwnerDashboardSeriesMergeEx() {}

    /** One (doctor, date) → count. Used for visit counts. */
    public record DoctorDayCount(Long doctorMemberId, LocalDate date, long value) {}

    /** One (doctor, date) → amount. Used for gross and clinic share. */
    public record DoctorDayAmount(Long doctorMemberId, LocalDate date, BigDecimal value) {}

    public static List<DoctorSeriesDtoEx> merge(
        LocalDate from,
        LocalDate to,
        List<DoctorDayCount> visits,
        List<DoctorDayAmount> gross,
        List<DoctorDayAmount> clinicShare,
        Function<Long, String> doctorName
    ) {
        Map<Long, Map<LocalDate, Long>> visitsByDoctor = new HashMap<>();
        Map<Long, Map<LocalDate, BigDecimal>> grossByDoctor = new HashMap<>();
        Map<Long, Map<LocalDate, BigDecimal>> shareByDoctor = new HashMap<>();
        TreeSet<Long> doctorIds = new TreeSet<>();

        for (DoctorDayCount v : visits) {
            doctorIds.add(v.doctorMemberId());
            visitsByDoctor.computeIfAbsent(v.doctorMemberId(), id -> new HashMap<>()).put(v.date(), v.value());
        }
        for (DoctorDayAmount g : gross) {
            doctorIds.add(g.doctorMemberId());
            grossByDoctor.computeIfAbsent(g.doctorMemberId(), id -> new HashMap<>()).put(g.date(), g.value());
        }
        for (DoctorDayAmount s : clinicShare) {
            doctorIds.add(s.doctorMemberId());
            shareByDoctor.computeIfAbsent(s.doctorMemberId(), id -> new HashMap<>()).put(s.date(), s.value());
        }

        List<DoctorSeriesDtoEx> result = new ArrayList<>();
        for (Long doctorId : doctorIds) {
            Map<LocalDate, Long> doctorVisits = visitsByDoctor.getOrDefault(doctorId, Map.of());
            Map<LocalDate, BigDecimal> doctorGross = grossByDoctor.getOrDefault(doctorId, Map.of());
            Map<LocalDate, BigDecimal> doctorShare = shareByDoctor.getOrDefault(doctorId, Map.of());

            List<DayPointDtoEx> days = new ArrayList<>();
            for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
                days.add(
                    new DayPointDtoEx(
                        d,
                        doctorVisits.getOrDefault(d, 0L),
                        doctorGross.getOrDefault(d, BigDecimal.ZERO),
                        doctorShare.getOrDefault(d, BigDecimal.ZERO)
                    )
                );
            }
            result.add(new DoctorSeriesDtoEx(doctorId, doctorName.apply(doctorId), days));
        }
        return result;
    }

    /** {@code noShows / (noShows + visits)}, rounded to 4dp; zero if nothing happened (no divide-by-zero). */
    public static BigDecimal noShowRate(long noShows, long visits) {
        long denom = noShows + visits;
        if (denom == 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(noShows).divide(BigDecimal.valueOf(denom), 4, RoundingMode.HALF_UP);
    }
}
