package com.remotiex.clinicos.service.ex.util;

import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.service.ex.dto.OwnerDashboardDtoEx.DayPointDtoEx;
import com.remotiex.clinicos.service.ex.dto.OwnerDashboardDtoEx.DoctorSeriesDtoEx;
import com.remotiex.clinicos.service.ex.util.OwnerDashboardSeriesMergeEx.DoctorDayAmount;
import com.remotiex.clinicos.service.ex.util.OwnerDashboardSeriesMergeEx.DoctorDayCount;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pure-logic tests for the owner dashboard's (F1) per-doctor series merge and no-show-rate math — no
 * DB, no Spring, same spirit as {@code CompensationAllocatorExTest}.
 */
class OwnerDashboardSeriesMergeExTest {

    private static final LocalDate D1 = LocalDate.of(2026, 7, 13);
    private static final LocalDate D2 = LocalDate.of(2026, 7, 14);

    @Test
    @DisplayName("a doctor with zero activity all period is absent, not an all-zero row")
    void doctorWithNoActivityIsAbsent() {
        List<DoctorSeriesDtoEx> result = OwnerDashboardSeriesMergeEx.merge(D1, D2, List.of(), List.of(), List.of(), id -> "unused");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("missing days for an active doctor are zero-filled, not skipped")
    void zeroFillsMissingDays() {
        // doctor 5 only has a visit on D1 — D2 must still appear, zeroed.
        List<DoctorDayCount> visits = List.of(new DoctorDayCount(5L, D1, 3));
        Map<Long, String> names = Map.of(5L, "د. أحمد");

        List<DoctorSeriesDtoEx> result = OwnerDashboardSeriesMergeEx.merge(D1, D2, visits, List.of(), List.of(), names::get);

        assertThat(result).hasSize(1);
        DoctorSeriesDtoEx doctor = result.get(0);
        assertThat(doctor.doctorMemberId()).isEqualTo(5L);
        assertThat(doctor.doctorName()).isEqualTo("د. أحمد");
        assertThat(doctor.days()).containsExactly(
            new DayPointDtoEx(D1, 3, BigDecimal.ZERO, BigDecimal.ZERO),
            new DayPointDtoEx(D2, 0, BigDecimal.ZERO, BigDecimal.ZERO)
        );
    }

    @Test
    @DisplayName("doctor set is the union across visits/gross/clinicShare, not the intersection")
    void unionsDoctorsAcrossInputs() {
        List<DoctorDayCount> visits = List.of(new DoctorDayCount(1L, D1, 2));
        List<DoctorDayAmount> gross = List.of(new DoctorDayAmount(2L, D1, BigDecimal.valueOf(400)));

        List<DoctorSeriesDtoEx> result = OwnerDashboardSeriesMergeEx.merge(D1, D1, visits, gross, List.of(), id -> null);

        assertThat(result).extracting(DoctorSeriesDtoEx::doctorMemberId).containsExactlyInAnyOrder(1L, 2L);
    }

    @Test
    @DisplayName("noShowRate: zero denominator never divides by zero")
    void noShowRateZeroDenominator() {
        assertThat(OwnerDashboardSeriesMergeEx.noShowRate(0, 0)).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("noShowRate: 1 no-show of 4 total visits+no-shows ⇒ 0.25")
    void noShowRateComputesFraction() {
        assertThat(OwnerDashboardSeriesMergeEx.noShowRate(1, 3)).isEqualByComparingTo(new BigDecimal("0.2500"));
    }
}
