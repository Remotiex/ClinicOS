package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.BookingMode;

public record ShiftTemplateDtoEx(
    Long id,
    Long doctorMemberId,
    String doctorName,
    Integer weekday,
    String startTime,
    String endTime,
    Integer capacity,
    BookingMode bookingMode,
    Boolean active
) {}
