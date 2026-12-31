package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class PaymobAttemptTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static PaymobAttempt getPaymobAttemptSample1() {
        return new PaymobAttempt()
            .id(1L)
            .reference("reference1")
            .paymobIntentionId("paymobIntentionId1")
            .paymobOrderId("paymobOrderId1")
            .paymobTransactionId("paymobTransactionId1")
            .error("error1");
    }

    public static PaymobAttempt getPaymobAttemptSample2() {
        return new PaymobAttempt()
            .id(2L)
            .reference("reference2")
            .paymobIntentionId("paymobIntentionId2")
            .paymobOrderId("paymobOrderId2")
            .paymobTransactionId("paymobTransactionId2")
            .error("error2");
    }

    public static PaymobAttempt getPaymobAttemptRandomSampleGenerator() {
        return new PaymobAttempt()
            .id(longCount.incrementAndGet())
            .reference(UUID.randomUUID().toString())
            .paymobIntentionId(UUID.randomUUID().toString())
            .paymobOrderId(UUID.randomUUID().toString())
            .paymobTransactionId(UUID.randomUUID().toString())
            .error(UUID.randomUUID().toString());
    }
}
