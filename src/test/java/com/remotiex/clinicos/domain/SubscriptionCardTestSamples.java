package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class SubscriptionCardTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static SubscriptionCard getSubscriptionCardSample1() {
        return new SubscriptionCard().id(1L).tokenCipher("tokenCipher1").lastFour("lastFour1").brand("brand1");
    }

    public static SubscriptionCard getSubscriptionCardSample2() {
        return new SubscriptionCard().id(2L).tokenCipher("tokenCipher2").lastFour("lastFour2").brand("brand2");
    }

    public static SubscriptionCard getSubscriptionCardRandomSampleGenerator() {
        return new SubscriptionCard()
            .id(longCount.incrementAndGet())
            .tokenCipher(UUID.randomUUID().toString())
            .lastFour(UUID.randomUUID().toString())
            .brand(UUID.randomUUID().toString());
    }
}
