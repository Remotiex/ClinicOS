package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class SubscriptionPaymentTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static SubscriptionPayment getSubscriptionPaymentSample1() {
        return new SubscriptionPayment().id(1L).reference("reference1").recordedBy("recordedBy1");
    }

    public static SubscriptionPayment getSubscriptionPaymentSample2() {
        return new SubscriptionPayment().id(2L).reference("reference2").recordedBy("recordedBy2");
    }

    public static SubscriptionPayment getSubscriptionPaymentRandomSampleGenerator() {
        return new SubscriptionPayment()
            .id(longCount.incrementAndGet())
            .reference(UUID.randomUUID().toString())
            .recordedBy(UUID.randomUUID().toString());
    }
}
