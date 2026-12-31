package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class PlanEntitlementTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static PlanEntitlement getPlanEntitlementSample1() {
        return new PlanEntitlement().id(1L).maximum(1);
    }

    public static PlanEntitlement getPlanEntitlementSample2() {
        return new PlanEntitlement().id(2L).maximum(2);
    }

    public static PlanEntitlement getPlanEntitlementRandomSampleGenerator() {
        return new PlanEntitlement().id(longCount.incrementAndGet()).maximum(intCount.incrementAndGet());
    }
}
