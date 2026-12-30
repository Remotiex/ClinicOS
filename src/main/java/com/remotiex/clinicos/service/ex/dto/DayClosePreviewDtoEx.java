package com.remotiex.clinicos.service.ex.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Read-only look at what closing a day WOULD do (S-07). Computes nothing permanent: no rent accrues,
 * no shift closes, no DayClose row is written — so the receptionist can see the discrepancy BEFORE
 * committing, and can safely call this as many times as she likes.
 *
 * <p>The FE computes {@code discrepancy = countedCash - expectedCash} as she types.
 */
public record DayClosePreviewDtoEx(
    LocalDate date,
    BigDecimal expectedCash,
    boolean alreadyClosed,
    int shiftsToClose,
    int pendingRentAccruals,
    /** Booked for this day, never checked in and nothing paid. */
    List<NotArrivedDtoEx> notArrived
) {
    public record NotArrivedDtoEx(Long bookingId, String patientName, String doctorName, Integer queueNumber, String startTime) {}
}
