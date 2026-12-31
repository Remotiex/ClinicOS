package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class ClinicSubscriptionTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static ClinicSubscription getClinicSubscriptionSample1() {
        return new ClinicSubscription().id(1L).billingDay(1).graceDays(1);
    }

    public static ClinicSubscription getClinicSubscriptionSample2() {
        return new ClinicSubscription().id(2L).billingDay(2).graceDays(2);
    }

    public static ClinicSubscription getClinicSubscriptionRandomSampleGenerator() {
        return new ClinicSubscription()
            .id(longCount.incrementAndGet())
            .billingDay(intCount.incrementAndGet())
            .graceDays(intCount.incrementAndGet());
    }
}
