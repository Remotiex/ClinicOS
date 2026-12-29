package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class SubscriptionEventTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static SubscriptionEvent getSubscriptionEventSample1() {
        return new SubscriptionEvent().id(1L).detail("detail1").actorLogin("actorLogin1");
    }

    public static SubscriptionEvent getSubscriptionEventSample2() {
        return new SubscriptionEvent().id(2L).detail("detail2").actorLogin("actorLogin2");
    }

    public static SubscriptionEvent getSubscriptionEventRandomSampleGenerator() {
        return new SubscriptionEvent()
            .id(longCount.incrementAndGet())
            .detail(UUID.randomUUID().toString())
            .actorLogin(UUID.randomUUID().toString());
    }
}
