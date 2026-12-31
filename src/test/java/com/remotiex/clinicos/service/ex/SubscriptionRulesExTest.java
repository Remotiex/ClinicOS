package com.remotiex.clinicos.service.ex;

import static com.remotiex.clinicos.domain.enumeration.BillingInterval.MONTHLY;
import static com.remotiex.clinicos.domain.enumeration.BillingInterval.YEARLY;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.domain.ClinicSubscription;
import com.remotiex.clinicos.domain.SubscriptionPlanVersion;
import com.remotiex.clinicos.domain.enumeration.PlanFeature;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class SubscriptionRulesExTest {

    @Test
    void periodsKeepTheirDayThroughShortMonths() {
        LocalDate february = SubscriptionRulesEx.periodEnd(LocalDate.of(2027, 1, 31), 31, MONTHLY);
        assertThat(february).isEqualTo("2027-02-28");
        LocalDate march = SubscriptionRulesEx.periodEnd(february, 31, MONTHLY);
        assertThat(march).isEqualTo("2027-03-31");
        assertThat(SubscriptionRulesEx.periodEnd(march, 31, MONTHLY)).isEqualTo("2027-04-30");
        assertThat(SubscriptionRulesEx.periodEnd(LocalDate.of(2027, 12, 15), 15, MONTHLY)).isEqualTo("2028-01-15");
    }

    @Test
    void yearlyPeriodsSurviveALeapDay() {
        LocalDate next = SubscriptionRulesEx.periodEnd(LocalDate.of(2028, 2, 29), 29, YEARLY);
        assertThat(next).isEqualTo("2029-02-28");
        assertThat(SubscriptionRulesEx.periodEnd(LocalDate.of(2031, 2, 28), 29, YEARLY)).isEqualTo("2032-02-29");
    }

    @Test
    void vatIsAddedAndRoundedToThePiastre() {
        assertThat(SubscriptionRulesEx.vat(new BigDecimal("499"))).isEqualByComparingTo("69.86");
        assertThat(SubscriptionRulesEx.vat(new BigDecimal("999"))).isEqualByComparingTo("139.86");
        assertThat(SubscriptionRulesEx.vat(new BigDecimal("0.25"))).isEqualByComparingTo("0.04");
    }

    @Test
    void anUpgradeCostsTheDifferenceForTheDaysLeft() {
        // 10 of April's 30 days.
        assertThat(upgrade("2027-04-21", "2027-05-01", 1)).isEqualByComparingTo("166.67");
        // The whole period.
        assertThat(upgrade("2027-04-01", "2027-05-01", 1)).isEqualByComparingTo("500.00");
        // Also a month that was paid early: 5 days of April and all of May.
        assertThat(upgrade("2027-04-26", "2027-06-01", 1)).isEqualByComparingTo("580.65");
    }

    /** Egypt's clocks go forward on 30 April 2027 and back on 29 October 2027. A day must not be lost or gained. */
    @Test
    void clockChangesDoNotChangeAPrice() {
        assertThat(upgrade("2027-04-29", "2027-05-15", 15)).isEqualByComparingTo("266.67"); // 16 of 30 days
        assertThat(upgrade("2027-10-28", "2027-11-15", 15)).isEqualByComparingTo("290.32"); // 18 of 31 days
    }

    @Test
    void aDearerPriceStartsWithTheFirstPeriodAfterTheNotice() {
        ClinicSubscription subscription = new ClinicSubscription()
            .coveredUntil(LocalDate.of(2027, 1, 31))
            .billingDay(31)
            .planVersion(new SubscriptionPlanVersion().billingInterval(MONTHLY));
        assertThat(SubscriptionRulesEx.firstPeriodFrom(LocalDate.of(2027, 1, 31), subscription)).isEqualTo("2027-01-31");
        assertThat(SubscriptionRulesEx.firstPeriodFrom(LocalDate.of(2027, 2, 1), subscription)).isEqualTo("2027-02-28");
        assertThat(SubscriptionRulesEx.firstPeriodFrom(LocalDate.of(2027, 3, 1), subscription)).isEqualTo("2027-03-31");
    }

    @Test
    void aYearlyPriceIsComparedByTheMonth() {
        SubscriptionPlanVersion yearly = new SubscriptionPlanVersion().billingInterval(YEARLY).price(new BigDecimal("12000"));
        assertThat(SubscriptionRulesEx.monthlyPrice(yearly)).isEqualByComparingTo("1000");
    }

    @Test
    void aMissingMaximumMeansNoLimit() {
        EntitlementEx three = new EntitlementEx(PlanFeature.DOCTORS, true, 3, EntitlementEx.Source.PACKAGE);
        EntitlementEx any = new EntitlementEx(PlanFeature.DOCTORS, true, null, EntitlementEx.Source.PACKAGE);
        assertThat(three.covers(3)).isTrue();
        assertThat(three.covers(4)).isFalse();
        assertThat(any.covers(400)).isTrue();
        assertThat(any.atLeast(three)).isTrue();
        assertThat(three.atLeast(any)).isFalse();
        assertThat(three.better(any)).isEqualTo(any);
    }

    private static BigDecimal upgrade(String today, String coveredUntil, int billingDay) {
        return SubscriptionRulesEx.upgradePrice(
            new BigDecimal("499"),
            new BigDecimal("999"),
            LocalDate.parse(today),
            LocalDate.parse(coveredUntil),
            billingDay,
            MONTHLY
        );
    }
}
