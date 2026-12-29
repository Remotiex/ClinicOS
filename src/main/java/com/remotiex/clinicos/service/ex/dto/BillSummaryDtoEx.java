package com.remotiex.clinicos.service.ex.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * The checkout screen. {@code balance = totalDue - totalPaid}; a positive balance at DONE becomes a
 * receivable against the patient (a walkout still closes the visit — the queue never waits for money).
 */
public record BillSummaryDtoEx(
    Long bookingId,
    String patientName,
    List<BookingLineDtoEx> lines,
    BigDecimal totalDue,
    BigDecimal totalPaid,
    BigDecimal balance
) {}
