package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class PatientAccountTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static PatientAccount getPatientAccountSample1() {
        return new PatientAccount().id(1L).phone("phone1").blockReason("blockReason1");
    }

    public static PatientAccount getPatientAccountSample2() {
        return new PatientAccount().id(2L).phone("phone2").blockReason("blockReason2");
    }

    public static PatientAccount getPatientAccountRandomSampleGenerator() {
        return new PatientAccount()
            .id(longCount.incrementAndGet())
            .phone(UUID.randomUUID().toString())
            .blockReason(UUID.randomUUID().toString());
    }
}
