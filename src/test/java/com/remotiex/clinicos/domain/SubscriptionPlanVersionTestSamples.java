package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class SubscriptionPlanVersionTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static SubscriptionPlanVersion getSubscriptionPlanVersionSample1() {
        return new SubscriptionPlanVersion()
            .id(1L)
            .versionNo(1)
            .nameAr("nameAr1")
            .nameEn("nameEn1")
            .revision(1)
            .updatedBy("updatedBy1")
            .publishedBy("publishedBy1");
    }

    public static SubscriptionPlanVersion getSubscriptionPlanVersionSample2() {
        return new SubscriptionPlanVersion()
            .id(2L)
            .versionNo(2)
            .nameAr("nameAr2")
            .nameEn("nameEn2")
            .revision(2)
            .updatedBy("updatedBy2")
            .publishedBy("publishedBy2");
    }

    public static SubscriptionPlanVersion getSubscriptionPlanVersionRandomSampleGenerator() {
        return new SubscriptionPlanVersion()
            .id(longCount.incrementAndGet())
            .versionNo(intCount.incrementAndGet())
            .nameAr(UUID.randomUUID().toString())
            .nameEn(UUID.randomUUID().toString())
            .revision(intCount.incrementAndGet())
            .updatedBy(UUID.randomUUID().toString())
            .publishedBy(UUID.randomUUID().toString());
    }
}
