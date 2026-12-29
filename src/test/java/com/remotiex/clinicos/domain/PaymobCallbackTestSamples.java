package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class PaymobCallbackTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static PaymobCallback getPaymobCallbackSample1() {
        return new PaymobCallback().id(1L).eventKey("eventKey1").error("error1");
    }

    public static PaymobCallback getPaymobCallbackSample2() {
        return new PaymobCallback().id(2L).eventKey("eventKey2").error("error2");
    }

    public static PaymobCallback getPaymobCallbackRandomSampleGenerator() {
        return new PaymobCallback()
            .id(longCount.incrementAndGet())
            .eventKey(UUID.randomUUID().toString())
            .error(UUID.randomUUID().toString());
    }
}
