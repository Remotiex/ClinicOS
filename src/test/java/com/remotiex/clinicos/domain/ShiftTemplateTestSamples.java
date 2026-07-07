package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class ShiftTemplateTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static ShiftTemplate getShiftTemplateSample1() {
        return new ShiftTemplate().id(1L).weekday(1).startTime("startTime1").endTime("endTime1").capacity(1);
    }

    public static ShiftTemplate getShiftTemplateSample2() {
        return new ShiftTemplate().id(2L).weekday(2).startTime("startTime2").endTime("endTime2").capacity(2);
    }

    public static ShiftTemplate getShiftTemplateRandomSampleGenerator() {
        return new ShiftTemplate()
            .id(longCount.incrementAndGet())
            .weekday(intCount.incrementAndGet())
            .startTime(UUID.randomUUID().toString())
            .endTime(UUID.randomUUID().toString())
            .capacity(intCount.incrementAndGet());
    }
}
