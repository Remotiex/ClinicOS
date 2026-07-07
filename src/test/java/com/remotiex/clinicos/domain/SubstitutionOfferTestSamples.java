package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class SubstitutionOfferTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static SubstitutionOffer getSubstitutionOfferSample1() {
        return new SubstitutionOffer().id(1L);
    }

    public static SubstitutionOffer getSubstitutionOfferSample2() {
        return new SubstitutionOffer().id(2L);
    }

    public static SubstitutionOffer getSubstitutionOfferRandomSampleGenerator() {
        return new SubstitutionOffer().id(longCount.incrementAndGet());
    }
}
