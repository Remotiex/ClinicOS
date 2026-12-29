package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.ClinicSubscription;
import com.remotiex.clinicos.domain.SubscriptionPlan;
import com.remotiex.clinicos.domain.enumeration.BillingInterval;
import com.remotiex.clinicos.domain.enumeration.SubscriptionStatus;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;

/**
 * The numbers and dates of a clinic's subscription to ClinicOS. Periods are whole clinic-local days, and their end
 * is the first day after them, so daylight saving can't move or shorten one.
 */
public final class SubscriptionRulesEx {

    public static final int TRIAL_DAYS = 14;

    /** After the cover ends, before the clinic becomes read-only. */
    public static final int GRACE_DAYS = 7;

    /** The next period is invoiced this long before it starts. */
    public static final int INVOICE_LEAD_DAYS = 7;

    /** Egypt's VAT in percent, added to every price. */
    public static final BigDecimal VAT_RATE = new BigDecimal("14");

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private SubscriptionRulesEx() {}

    /** The end of a period that starts on {@code start}. A month without the billing day ends it on its last day. */
    public static LocalDate periodEnd(LocalDate start, int billingDay, BillingInterval interval) {
        return onBillingDay(YearMonth.from(start).plusMonths(months(interval)), billingDay);
    }

    public static BigDecimal vat(BigDecimal net) {
        return net.multiply(VAT_RATE).divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }

    /** What moving to a dearer plan costs for the days that are already covered at the old price. */
    public static BigDecimal upgradePrice(
        BigDecimal oldPrice,
        BigDecimal newPrice,
        LocalDate today,
        LocalDate coveredUntil,
        int billingDay,
        BillingInterval interval
    ) {
        LocalDate periodStart = onBillingDay(YearMonth.from(coveredUntil).minusMonths(months(interval)), billingDay);
        BigDecimal daysLeft = BigDecimal.valueOf(ChronoUnit.DAYS.between(today, coveredUntil));
        BigDecimal daysInPeriod = BigDecimal.valueOf(ChronoUnit.DAYS.between(periodStart, coveredUntil));
        return newPrice.subtract(oldPrice).multiply(daysLeft).divide(daysInPeriod, 2, RoundingMode.HALF_UP);
    }

    /**
     * What a clinic pays us a year, before VAT. It counts from its first payment, also during the days of grace, until it
     * becomes read-only or gets a free period; then from its next payment.
     */
    static BigDecimal annualRevenue(ClinicSubscription subscription) {
        boolean pays =
            subscription.getStatus() == SubscriptionStatus.ACTIVE ||
            (subscription.getStatus() == SubscriptionStatus.PAST_DUE && subscription.getAnnualRevenue().signum() > 0);
        if (!pays) {
            return BigDecimal.ZERO;
        }
        int periods = 12 / months(subscription.getPlan().getBillingInterval());
        return subscription.getAgreedPrice().multiply(BigDecimal.valueOf(periods));
    }

    public static boolean fits(SubscriptionPlan plan, long doctors, long receptionists) {
        return (
            (plan.getMaxDoctors() == null || doctors <= plan.getMaxDoctors()) &&
            (plan.getMaxReceptionists() == null || receptionists <= plan.getMaxReceptionists())
        );
    }

    private static LocalDate onBillingDay(YearMonth month, int billingDay) {
        return month.atDay(Math.min(billingDay, month.lengthOfMonth()));
    }

    private static int months(BillingInterval interval) {
        return interval == BillingInterval.YEARLY ? 12 : 1;
    }
}
