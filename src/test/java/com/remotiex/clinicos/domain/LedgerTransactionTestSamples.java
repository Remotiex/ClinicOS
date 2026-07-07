package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class LedgerTransactionTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static LedgerTransaction getLedgerTransactionSample1() {
        return new LedgerTransaction()
            .id(1L)
            .overrideReason("overrideReason1")
            .clientId(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa"));
    }

    public static LedgerTransaction getLedgerTransactionSample2() {
        return new LedgerTransaction()
            .id(2L)
            .overrideReason("overrideReason2")
            .clientId(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367"));
    }

    public static LedgerTransaction getLedgerTransactionRandomSampleGenerator() {
        return new LedgerTransaction()
            .id(longCount.incrementAndGet())
            .overrideReason(UUID.randomUUID().toString())
            .clientId(UUID.randomUUID());
    }
}
