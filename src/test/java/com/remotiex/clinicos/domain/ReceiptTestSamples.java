package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class ReceiptTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static Receipt getReceiptSample1() {
        return new Receipt().id(1L).receiptNo(1L).version(1).publicToken("publicToken1");
    }

    public static Receipt getReceiptSample2() {
        return new Receipt().id(2L).receiptNo(2L).version(2).publicToken("publicToken2");
    }

    public static Receipt getReceiptRandomSampleGenerator() {
        return new Receipt()
            .id(longCount.incrementAndGet())
            .receiptNo(longCount.incrementAndGet())
            .version(intCount.incrementAndGet())
            .publicToken(UUID.randomUUID().toString());
    }
}
