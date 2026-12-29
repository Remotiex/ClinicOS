package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class AuditLogTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static AuditLog getAuditLogSample1() {
        return new AuditLog().id(1L).entityName("entityName1").entityId("entityId1").action("action1").actorLogin("actorLogin1");
    }

    public static AuditLog getAuditLogSample2() {
        return new AuditLog().id(2L).entityName("entityName2").entityId("entityId2").action("action2").actorLogin("actorLogin2");
    }

    public static AuditLog getAuditLogRandomSampleGenerator() {
        return new AuditLog()
            .id(longCount.incrementAndGet())
            .entityName(UUID.randomUUID().toString())
            .entityId(UUID.randomUUID().toString())
            .action(UUID.randomUUID().toString())
            .actorLogin(UUID.randomUUID().toString());
    }
}
