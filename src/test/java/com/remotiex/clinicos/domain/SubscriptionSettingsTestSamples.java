package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class SubscriptionSettingsTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static SubscriptionSettings getSubscriptionSettingsSample1() {
        return new SubscriptionSettings().id(1L).trialDays(1).graceDays(1).updatedBy("updatedBy1");
    }

    public static SubscriptionSettings getSubscriptionSettingsSample2() {
        return new SubscriptionSettings().id(2L).trialDays(2).graceDays(2).updatedBy("updatedBy2");
    }

    public static SubscriptionSettings getSubscriptionSettingsRandomSampleGenerator() {
        return new SubscriptionSettings()
            .id(longCount.incrementAndGet())
            .trialDays(intCount.incrementAndGet())
            .graceDays(intCount.incrementAndGet())
            .updatedBy(UUID.randomUUID().toString());
    }
}
