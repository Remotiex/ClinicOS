package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.BookingState;
import com.remotiex.clinicos.domain.enumeration.PaymentMethod;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * The checkout screen. {@code balance = totalDue - totalPaid}; a positive balance at DONE becomes a
 * receivable against the patient (a walkout still closes the visit — the queue never waits for money).
 */
public record BillSummaryDtoEx(
    Long bookingId,
    String patientName,
    BookingState state,
    List<BookingLineDtoEx> lines,
    BigDecimal totalDue,
    BigDecimal totalPaid,
    BigDecimal balance,
    /** Every amount above is null: this doctor is on a salary and the clinic doesn't show what visits bring in (FR-54). */
    boolean amountsHidden,
    List<PaidDtoEx> payments,
    /** Whether transfer screenshots can be uploaded on this server. */
    boolean proofUploads
) {
    /** A payment on this visit. One that was cancelled is left out. */
    public record PaidDtoEx(Long id, PaymentMethod method, BigDecimal amount, Instant at, String recordedBy, boolean hasProof) {}
}
