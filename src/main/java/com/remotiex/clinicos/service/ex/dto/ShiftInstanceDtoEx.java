package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.ShiftStatus;
import java.time.LocalDate;

/**
 * A dated shift occurrence. {@code issued} = numbers already handed out ({@code nextQueueNumber - 1});
 * {@code remaining} = capacity left (may go negative with overbooks, which is intentional).
 */
public record ShiftInstanceDtoEx(
    Long id,
    Long templateId,
    Long doctorMemberId,
    String doctorName,
    LocalDate date,
    String startTime,
    String endTime,
    Integer capacity,
    ShiftStatus status,
    Integer nextQueueNumber,
    Integer issued,
    Integer remaining
) {}
