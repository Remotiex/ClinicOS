package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.NoticeKind;
import java.time.Instant;

/** @param read whether the person asking has read it, in any of their clinics */
public record NoticeDtoEx(
    Long id,
    NoticeKind kind,
    String titleAr,
    String titleEn,
    String bodyAr,
    String bodyEn,
    Instant publishedAt,
    boolean read
) {}
