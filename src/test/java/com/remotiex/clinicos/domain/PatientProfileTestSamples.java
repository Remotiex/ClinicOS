package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class PatientProfileTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static PatientProfile getPatientProfileSample1() {
        return new PatientProfile()
            .id(1L)
            .fullName("fullName1")
            .birthYear(1)
            .gender("gender1")
            .clientId(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa"))
            .fileNumber("fileNumber1");
    }

    public static PatientProfile getPatientProfileSample2() {
        return new PatientProfile()
            .id(2L)
            .fullName("fullName2")
            .birthYear(2)
            .gender("gender2")
            .clientId(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367"))
            .fileNumber("fileNumber2");
    }

    public static PatientProfile getPatientProfileRandomSampleGenerator() {
        return new PatientProfile()
            .id(longCount.incrementAndGet())
            .fullName(UUID.randomUUID().toString())
            .birthYear(intCount.incrementAndGet())
            .gender(UUID.randomUUID().toString())
            .clientId(UUID.randomUUID())
            .fileNumber(UUID.randomUUID().toString());
    }
}
