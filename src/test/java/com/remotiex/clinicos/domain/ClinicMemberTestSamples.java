package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class ClinicMemberTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static ClinicMember getClinicMemberSample1() {
        return new ClinicMember().id(1L);
    }

    public static ClinicMember getClinicMemberSample2() {
        return new ClinicMember().id(2L);
    }

    public static ClinicMember getClinicMemberRandomSampleGenerator() {
        return new ClinicMember().id(longCount.incrementAndGet());
    }
}
