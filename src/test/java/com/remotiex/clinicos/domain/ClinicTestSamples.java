package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class ClinicTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static Clinic getClinicSample1() {
        return new Clinic()
            .id(1L)
            .name("name1")
            .slug("slug1")
            .specialty("specialty1")
            .address("address1")
            .phone("phone1")
            .whatsappNumber("whatsappNumber1")
            .pendingTtlMinutes(1)
            .noShowAutoHours(1);
    }

    public static Clinic getClinicSample2() {
        return new Clinic()
            .id(2L)
            .name("name2")
            .slug("slug2")
            .specialty("specialty2")
            .address("address2")
            .phone("phone2")
            .whatsappNumber("whatsappNumber2")
            .pendingTtlMinutes(2)
            .noShowAutoHours(2);
    }

    public static Clinic getClinicRandomSampleGenerator() {
        return new Clinic()
            .id(longCount.incrementAndGet())
            .name(UUID.randomUUID().toString())
            .slug(UUID.randomUUID().toString())
            .specialty(UUID.randomUUID().toString())
            .address(UUID.randomUUID().toString())
            .phone(UUID.randomUUID().toString())
            .whatsappNumber(UUID.randomUUID().toString())
            .pendingTtlMinutes(intCount.incrementAndGet())
            .noShowAutoHours(intCount.incrementAndGet());
    }
}
