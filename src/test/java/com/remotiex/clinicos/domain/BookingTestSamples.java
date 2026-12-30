package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class BookingTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static Booking getBookingSample1() {
        return new Booking()
            .id(1L)
            .queueNumber(1)
            .queuePosition(1)
            .cancellationReason("cancellationReason1")
            .clientId(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa"))
            .publicToken("publicToken1");
    }

    public static Booking getBookingSample2() {
        return new Booking()
            .id(2L)
            .queueNumber(2)
            .queuePosition(2)
            .cancellationReason("cancellationReason2")
            .clientId(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367"))
            .publicToken("publicToken2");
    }

    public static Booking getBookingRandomSampleGenerator() {
        return new Booking()
            .id(longCount.incrementAndGet())
            .queueNumber(intCount.incrementAndGet())
            .queuePosition(intCount.incrementAndGet())
            .cancellationReason(UUID.randomUUID().toString())
            .clientId(UUID.randomUUID())
            .publicToken(UUID.randomUUID().toString());
    }
}
