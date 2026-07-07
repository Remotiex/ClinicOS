package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class OperationTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static Operation getOperationSample1() {
        return new Operation()
            .id(1L)
            .durationMin(1)
            .operationType("operationType1")
            .patientName("patientName1")
            .clientId(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa"));
    }

    public static Operation getOperationSample2() {
        return new Operation()
            .id(2L)
            .durationMin(2)
            .operationType("operationType2")
            .patientName("patientName2")
            .clientId(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367"));
    }

    public static Operation getOperationRandomSampleGenerator() {
        return new Operation()
            .id(longCount.incrementAndGet())
            .durationMin(intCount.incrementAndGet())
            .operationType(UUID.randomUUID().toString())
            .patientName(UUID.randomUUID().toString())
            .clientId(UUID.randomUUID());
    }
}
