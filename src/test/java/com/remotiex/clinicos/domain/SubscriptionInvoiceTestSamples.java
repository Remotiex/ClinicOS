package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class SubscriptionInvoiceTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static SubscriptionInvoice getSubscriptionInvoiceSample1() {
        return new SubscriptionInvoice().id(1L).periodKey("periodKey1");
    }

    public static SubscriptionInvoice getSubscriptionInvoiceSample2() {
        return new SubscriptionInvoice().id(2L).periodKey("periodKey2");
    }

    public static SubscriptionInvoice getSubscriptionInvoiceRandomSampleGenerator() {
        return new SubscriptionInvoice().id(longCount.incrementAndGet()).periodKey(UUID.randomUUID().toString());
    }
}
