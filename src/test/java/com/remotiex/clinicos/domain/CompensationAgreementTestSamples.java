package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class CompensationAgreementTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static CompensationAgreement getCompensationAgreementSample1() {
        return new CompensationAgreement().id(1L);
    }

    public static CompensationAgreement getCompensationAgreementSample2() {
        return new CompensationAgreement().id(2L);
    }

    public static CompensationAgreement getCompensationAgreementRandomSampleGenerator() {
        return new CompensationAgreement().id(longCount.incrementAndGet());
    }
}
