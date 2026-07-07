package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class LedgerAccountTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static LedgerAccount getLedgerAccountSample1() {
        return new LedgerAccount().id(1L);
    }

    public static LedgerAccount getLedgerAccountSample2() {
        return new LedgerAccount().id(2L);
    }

    public static LedgerAccount getLedgerAccountRandomSampleGenerator() {
        return new LedgerAccount().id(longCount.incrementAndGet());
    }
}
