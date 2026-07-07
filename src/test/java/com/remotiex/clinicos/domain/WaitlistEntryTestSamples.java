package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class WaitlistEntryTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static WaitlistEntry getWaitlistEntrySample1() {
        return new WaitlistEntry().id(1L).position(1);
    }

    public static WaitlistEntry getWaitlistEntrySample2() {
        return new WaitlistEntry().id(2L).position(2);
    }

    public static WaitlistEntry getWaitlistEntryRandomSampleGenerator() {
        return new WaitlistEntry().id(longCount.incrementAndGet()).position(intCount.incrementAndGet());
    }
}
