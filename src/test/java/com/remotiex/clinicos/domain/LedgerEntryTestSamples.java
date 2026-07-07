package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class LedgerEntryTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static LedgerEntry getLedgerEntrySample1() {
        return new LedgerEntry().id(1L).memo("memo1");
    }

    public static LedgerEntry getLedgerEntrySample2() {
        return new LedgerEntry().id(2L).memo("memo2");
    }

    public static LedgerEntry getLedgerEntryRandomSampleGenerator() {
        return new LedgerEntry().id(longCount.incrementAndGet()).memo(UUID.randomUUID().toString());
    }
}
