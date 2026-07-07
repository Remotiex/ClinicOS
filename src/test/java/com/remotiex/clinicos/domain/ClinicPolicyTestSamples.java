package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class ClinicPolicyTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static ClinicPolicy getClinicPolicySample1() {
        return new ClinicPolicy().id(1L).version(1);
    }

    public static ClinicPolicy getClinicPolicySample2() {
        return new ClinicPolicy().id(2L).version(2);
    }

    public static ClinicPolicy getClinicPolicyRandomSampleGenerator() {
        return new ClinicPolicy().id(longCount.incrementAndGet()).version(intCount.incrementAndGet());
    }
}
