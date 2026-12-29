package com.remotiex.clinicos.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class NoticeReadTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static NoticeRead getNoticeReadSample1() {
        return new NoticeRead().id(1L);
    }

    public static NoticeRead getNoticeReadSample2() {
        return new NoticeRead().id(2L);
    }

    public static NoticeRead getNoticeReadRandomSampleGenerator() {
        return new NoticeRead().id(longCount.incrementAndGet());
    }
}
