package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class ExternalLocationTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static ExternalLocation getExternalLocationSample1() {
        return new ExternalLocation().id(1L).name("name1").area("area1");
    }

    public static ExternalLocation getExternalLocationSample2() {
        return new ExternalLocation().id(2L).name("name2").area("area2");
    }

    public static ExternalLocation getExternalLocationRandomSampleGenerator() {
        return new ExternalLocation().id(longCount.incrementAndGet()).name(UUID.randomUUID().toString()).area(UUID.randomUUID().toString());
    }
}
