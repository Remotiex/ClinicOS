package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class NoticeTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static Notice getNoticeSample1() {
        return new Notice().id(1L).titleAr("titleAr1").titleEn("titleEn1").bodyAr("bodyAr1").bodyEn("bodyEn1").publishedBy("publishedBy1");
    }

    public static Notice getNoticeSample2() {
        return new Notice().id(2L).titleAr("titleAr2").titleEn("titleEn2").bodyAr("bodyAr2").bodyEn("bodyEn2").publishedBy("publishedBy2");
    }

    public static Notice getNoticeRandomSampleGenerator() {
        return new Notice()
            .id(longCount.incrementAndGet())
            .titleAr(UUID.randomUUID().toString())
            .titleEn(UUID.randomUUID().toString())
            .bodyAr(UUID.randomUUID().toString())
            .bodyEn(UUID.randomUUID().toString())
            .publishedBy(UUID.randomUUID().toString());
    }
}
