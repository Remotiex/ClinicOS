package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class BookingEventTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static BookingEvent getBookingEventSample1() {
        return new BookingEvent().id(1L).reason("reason1");
    }

    public static BookingEvent getBookingEventSample2() {
        return new BookingEvent().id(2L).reason("reason2");
    }

    public static BookingEvent getBookingEventRandomSampleGenerator() {
        return new BookingEvent().id(longCount.incrementAndGet()).reason(UUID.randomUUID().toString());
    }
}
