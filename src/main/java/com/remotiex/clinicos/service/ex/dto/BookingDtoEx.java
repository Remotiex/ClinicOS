package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.BookingSource;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * A booking/visit. {@code queueNumber} is assigned once and never changes; {@code queuePosition} is
 * mutable (skip/return reorder the queue without touching the number).
 */
public record BookingDtoEx(
    Long bookingId,
    Long shiftInstanceId,
    BookingState state,
    Integer queueNumber,
    Integer queuePosition,
    Boolean isSkipped,
    Boolean isOverbook,
    BookingSource source,
    String cancellationReason,
    Long profileId,
    String patientName,
    String patientPhone,
    Long visitTypeServiceId,
    String visitTypeName,
    /** FR-04: the كشف this استشارة follows from, when applicable. */
    Long parentBookingId,
    UUID clientId,
    /** The visit's bill, filled in the queue only. Null elsewhere. */
    BigDecimal totalDue,
    BigDecimal totalPaid,
    /** Opens the patient's page for this booking. Only for the desk, when booking and in the queue. */
    String publicToken,
    /** When the patient accepted the clinic's policy on that page. */
    Instant policyAcceptedAt
) {}
