package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class BookingLineTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static BookingLine getBookingLineSample1() {
        return new BookingLine()
            .id(1L)
            .discountReason("discountReason1")
            .clientId(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa"))
            .priceReason("priceReason1");
    }

    public static BookingLine getBookingLineSample2() {
        return new BookingLine()
            .id(2L)
            .discountReason("discountReason2")
            .clientId(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367"))
            .priceReason("priceReason2");
    }

    public static BookingLine getBookingLineRandomSampleGenerator() {
        return new BookingLine()
            .id(longCount.incrementAndGet())
            .discountReason(UUID.randomUUID().toString())
            .clientId(UUID.randomUUID())
            .priceReason(UUID.randomUUID().toString());
    }
}
