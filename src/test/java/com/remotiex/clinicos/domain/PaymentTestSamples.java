package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class PaymentTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static Payment getPaymentSample1() {
        return new Payment().id(1L).screenshotUrl("screenshotUrl1").clientId(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa"));
    }

    public static Payment getPaymentSample2() {
        return new Payment().id(2L).screenshotUrl("screenshotUrl2").clientId(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367"));
    }

    public static Payment getPaymentRandomSampleGenerator() {
        return new Payment().id(longCount.incrementAndGet()).screenshotUrl(UUID.randomUUID().toString()).clientId(UUID.randomUUID());
    }
}
