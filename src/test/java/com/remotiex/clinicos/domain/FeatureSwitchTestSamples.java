package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class FeatureSwitchTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static FeatureSwitch getFeatureSwitchSample1() {
        return new FeatureSwitch().id(1L).reason("reason1").updatedBy("updatedBy1");
    }

    public static FeatureSwitch getFeatureSwitchSample2() {
        return new FeatureSwitch().id(2L).reason("reason2").updatedBy("updatedBy2");
    }

    public static FeatureSwitch getFeatureSwitchRandomSampleGenerator() {
        return new FeatureSwitch()
            .id(longCount.incrementAndGet())
            .reason(UUID.randomUUID().toString())
            .updatedBy(UUID.randomUUID().toString());
    }
}
