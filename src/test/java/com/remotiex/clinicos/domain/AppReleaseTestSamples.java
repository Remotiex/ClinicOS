package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class AppReleaseTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static AppRelease getAppReleaseSample1() {
        return new AppRelease().id(1L).oldestVersion("oldestVersion1").newestVersion("newestVersion1");
    }

    public static AppRelease getAppReleaseSample2() {
        return new AppRelease().id(2L).oldestVersion("oldestVersion2").newestVersion("newestVersion2");
    }

    public static AppRelease getAppReleaseRandomSampleGenerator() {
        return new AppRelease()
            .id(longCount.incrementAndGet())
            .oldestVersion(UUID.randomUUID().toString())
            .newestVersion(UUID.randomUUID().toString());
    }
}
