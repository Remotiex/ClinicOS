package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class ShiftInstanceTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static ShiftInstance getShiftInstanceSample1() {
        return new ShiftInstance().id(1L).startTime("startTime1").endTime("endTime1").capacity(1).nextQueueNumber(1);
    }

    public static ShiftInstance getShiftInstanceSample2() {
        return new ShiftInstance().id(2L).startTime("startTime2").endTime("endTime2").capacity(2).nextQueueNumber(2);
    }

    public static ShiftInstance getShiftInstanceRandomSampleGenerator() {
        return new ShiftInstance()
            .id(longCount.incrementAndGet())
            .startTime(UUID.randomUUID().toString())
            .endTime(UUID.randomUUID().toString())
            .capacity(intCount.incrementAndGet())
            .nextQueueNumber(intCount.incrementAndGet());
    }
}
