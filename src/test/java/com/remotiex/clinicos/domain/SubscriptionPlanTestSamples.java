package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class SubscriptionPlanTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static SubscriptionPlan getSubscriptionPlanSample1() {
        return new SubscriptionPlan().id(1L).code("code1");
    }

    public static SubscriptionPlan getSubscriptionPlanSample2() {
        return new SubscriptionPlan().id(2L).code("code2");
    }

    public static SubscriptionPlan getSubscriptionPlanRandomSampleGenerator() {
        return new SubscriptionPlan().id(longCount.incrementAndGet()).code(UUID.randomUUID().toString());
    }
}
