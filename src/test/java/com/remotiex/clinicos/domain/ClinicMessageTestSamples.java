package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class ClinicMessageTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static ClinicMessage getClinicMessageSample1() {
        return new ClinicMessage().id(1L).purpose("purpose1").toPhone("toPhone1").templateKey("templateKey1");
    }

    public static ClinicMessage getClinicMessageSample2() {
        return new ClinicMessage().id(2L).purpose("purpose2").toPhone("toPhone2").templateKey("templateKey2");
    }

    public static ClinicMessage getClinicMessageRandomSampleGenerator() {
        return new ClinicMessage()
            .id(longCount.incrementAndGet())
            .purpose(UUID.randomUUID().toString())
            .toPhone(UUID.randomUUID().toString())
            .templateKey(UUID.randomUUID().toString());
    }
}
