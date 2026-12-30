package com.remotiex.clinicos.web.rest.ex.vm;

import com.remotiex.clinicos.domain.enumeration.NoticeAudience;
import com.remotiex.clinicos.domain.enumeration.NoticeKind;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** @param lastDay the last day it is shown, or null until it is withdrawn */
public record PublishNoticeVM(
    @NotNull NoticeKind kind,
    @NotNull NoticeAudience audience,
    @NotBlank @Size(max = 120) String titleAr,
    @NotBlank @Size(max = 120) String titleEn,
    @NotBlank @Size(max = 1500) String bodyAr,
    @NotBlank @Size(max = 1500) String bodyEn,
    LocalDate lastDay
) {}
