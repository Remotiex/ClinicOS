package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class SubscriptionPlanTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static SubscriptionPlan getSubscriptionPlanSample1() {
        return new SubscriptionPlan().id(1L).code("code1").nameAr("nameAr1").nameEn("nameEn1").maxDoctors(1).maxReceptionists(1);
    }

    public static SubscriptionPlan getSubscriptionPlanSample2() {
        return new SubscriptionPlan().id(2L).code("code2").nameAr("nameAr2").nameEn("nameEn2").maxDoctors(2).maxReceptionists(2);
    }

    public static SubscriptionPlan getSubscriptionPlanRandomSampleGenerator() {
        return new SubscriptionPlan()
            .id(longCount.incrementAndGet())
            .code(UUID.randomUUID().toString())
            .nameAr(UUID.randomUUID().toString())
            .nameEn(UUID.randomUUID().toString())
            .maxDoctors(intCount.incrementAndGet())
            .maxReceptionists(intCount.incrementAndGet());
    }
}
