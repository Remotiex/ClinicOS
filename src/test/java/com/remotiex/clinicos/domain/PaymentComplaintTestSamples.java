package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class PaymentComplaintTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static PaymentComplaint getPaymentComplaintSample1() {
        return new PaymentComplaint().id(1L).note("note1");
    }

    public static PaymentComplaint getPaymentComplaintSample2() {
        return new PaymentComplaint().id(2L).note("note2");
    }

    public static PaymentComplaint getPaymentComplaintRandomSampleGenerator() {
        return new PaymentComplaint().id(longCount.incrementAndGet()).note(UUID.randomUUID().toString());
    }
}
