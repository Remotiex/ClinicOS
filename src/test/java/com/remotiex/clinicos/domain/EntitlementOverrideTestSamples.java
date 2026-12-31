package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class EntitlementOverrideTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static EntitlementOverride getEntitlementOverrideSample1() {
        return new EntitlementOverride().id(1L).maximum(1).reason("reason1").createdBy("createdBy1");
    }

    public static EntitlementOverride getEntitlementOverrideSample2() {
        return new EntitlementOverride().id(2L).maximum(2).reason("reason2").createdBy("createdBy2");
    }

    public static EntitlementOverride getEntitlementOverrideRandomSampleGenerator() {
        return new EntitlementOverride()
            .id(longCount.incrementAndGet())
            .maximum(intCount.incrementAndGet())
            .reason(UUID.randomUUID().toString())
            .createdBy(UUID.randomUUID().toString());
    }
}
