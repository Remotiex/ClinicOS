package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class ServiceItemTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static ServiceItem getServiceItemSample1() {
        return new ServiceItem().id(1L).nameAr("nameAr1").followupWindowDays(1);
    }

    public static ServiceItem getServiceItemSample2() {
        return new ServiceItem().id(2L).nameAr("nameAr2").followupWindowDays(2);
    }

    public static ServiceItem getServiceItemRandomSampleGenerator() {
        return new ServiceItem()
            .id(longCount.incrementAndGet())
            .nameAr(UUID.randomUUID().toString())
            .followupWindowDays(intCount.incrementAndGet());
    }
}
