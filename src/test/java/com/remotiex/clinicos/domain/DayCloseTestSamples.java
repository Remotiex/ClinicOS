package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class DayCloseTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static DayClose getDayCloseSample1() {
        return new DayClose().id(1L).note("note1");
    }

    public static DayClose getDayCloseSample2() {
        return new DayClose().id(2L).note("note2");
    }

    public static DayClose getDayCloseRandomSampleGenerator() {
        return new DayClose().id(longCount.incrementAndGet()).note(UUID.randomUUID().toString());
    }
}
