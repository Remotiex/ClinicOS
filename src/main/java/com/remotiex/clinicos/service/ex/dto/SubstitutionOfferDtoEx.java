package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.SubstitutionResponse;
import java.math.BigDecimal;

/**
 * A patient to call because another doctor takes their shift.
 *
 * @param priceDelta how much more (or less, if negative) the visit costs with the substitute; 0 when it stays the same
 */
public record SubstitutionOfferDtoEx(
    Long id,
    Long bookingId,
    String patientName,
    String patientPhone,
    Integer queueNumber,
    BigDecimal priceDelta,
    SubstitutionResponse response
) {}
