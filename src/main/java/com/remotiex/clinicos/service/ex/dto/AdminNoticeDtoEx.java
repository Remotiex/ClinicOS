package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.NoticeAudience;
import com.remotiex.clinicos.domain.enumeration.NoticeKind;
import java.time.Instant;
import java.time.LocalDate;

/** @param readers how many people pressed "Got it" */
public record AdminNoticeDtoEx(
    Long id,
    NoticeKind kind,
    NoticeAudience audience,
    String titleAr,
    String titleEn,
    String bodyAr,
    String bodyEn,
    Instant publishedAt,
    String publishedBy,
    LocalDate lastDay,
    State state,
    long readers
) {
    public enum State {
        SHOWN,
        ENDED,
        WITHDRAWN,
    }
}
