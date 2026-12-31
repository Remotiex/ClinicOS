package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class FeatureSwitchClinicTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static FeatureSwitchClinic getFeatureSwitchClinicSample1() {
        return new FeatureSwitchClinic().id(1L);
    }

    public static FeatureSwitchClinic getFeatureSwitchClinicSample2() {
        return new FeatureSwitchClinic().id(2L);
    }

    public static FeatureSwitchClinic getFeatureSwitchClinicRandomSampleGenerator() {
        return new FeatureSwitchClinic().id(longCount.incrementAndGet());
    }
}
