package com.remotiex.clinicos.service.ex;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.remotiex.clinicos.domain.CompensationAgreement;
import com.remotiex.clinicos.domain.enumeration.CompModel;
import com.remotiex.clinicos.repository.ex.CompensationAgreementRepositoryEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import org.springframework.stereotype.Service;

/**
 * Splits a collected amount between clinic and doctor.
 *
 * <p><b>Allocation happens at posting time, from the agreement effective on the VISIT DATE</b> — never
 * today's agreement. Changing an agreement later must never rewrite history.
 *
 * <p>Pilot supports PERCENTAGE and SHIFT_RENT. SALARY/HYBRID are schema-ready but not billable yet, so
 * they fail loudly rather than silently mis-splitting someone's money.
 */
@Service
public class CompensationAllocatorEx {

    private final CompensationAgreementRepositoryEx compensationRepositoryEx;
    private final ObjectMapper objectMapper;

    public CompensationAllocatorEx(CompensationAgreementRepositoryEx compensationRepositoryEx, ObjectMapper objectMapper) {
        this.compensationRepositoryEx = compensationRepositoryEx;
        this.objectMapper = objectMapper;
    }

    /** How one collected amount divides. {@code clinicShare + doctorShare == amount}, always. */
    public record Split(BigDecimal clinicShare, BigDecimal doctorShare, CompModel model, CompensationAgreement agreement) {}

    /**
     * @param visitDate the date the visit happened — this is what selects the agreement.
     */
    public Split split(Long clinicId, Long doctorMemberId, LocalDate visitDate, BigDecimal amount) {
        CompensationAgreement agreement = effectiveOn(clinicId, doctorMemberId, visitDate);

        BigDecimal doctorShare = switch (agreement.getModel()) {
            // Doctor takes a percentage; the clinic keeps the rest.
            case PERCENTAGE -> percentageOf(amount, doctorPct(agreement));
            // Renting doctor: the visit money is 100% his. The clinic earns rent separately
            // (SHIFT_RENT_ACCRUAL), which is what makes the settlement bidirectional (FR-53).
            case SHIFT_RENT -> amount;
            case SALARY, HYBRID -> throw new BadRequestAlertException(
                "Compensation model " + agreement.getModel() + " is not billable yet (pilot ships PERCENTAGE + SHIFT_RENT)",
                "compensation",
                "unsupportedcompmodel"
            );
        };

        BigDecimal clinicShare = amount.subtract(doctorShare);
        return new Split(clinicShare, doctorShare, agreement.getModel(), agreement);
    }

    /** The agreement in force on the visit date: effectiveFrom <= date <= effectiveTo (open-ended ok). */
    public CompensationAgreement effectiveOn(Long clinicId, Long doctorMemberId, LocalDate visitDate) {
        return compensationRepositoryEx
            .findByClinic_IdAndDoctorMember_IdOrderByEffectiveFromDesc(clinicId, doctorMemberId)
            .stream()
            .filter(a -> a.getEffectiveFrom() != null && !a.getEffectiveFrom().isAfter(visitDate))
            .filter(a -> a.getEffectiveTo() == null || !a.getEffectiveTo().isBefore(visitDate))
            .findFirst()
            .orElseThrow(() ->
                new BadRequestAlertException(
                    "No compensation agreement effective on " + visitDate + " for this doctor",
                    "compensation",
                    "noagreement"
                )
            );
    }

    /** {@code {"doctor_pct": 60}} — percent of the collected amount that goes to the doctor. */
    private BigDecimal doctorPct(CompensationAgreement agreement) {
        JsonNode params = parse(agreement);
        JsonNode pct = params.get("doctor_pct");
        if (pct == null || !pct.isNumber()) {
            throw new BadRequestAlertException("PERCENTAGE agreement is missing doctor_pct", "compensation", "badparams");
        }
        return pct.decimalValue();
    }

    /** {@code {"rent_per_shift": 500}} — what the doctor owes the clinic per shift. */
    public BigDecimal rentPerShift(CompensationAgreement agreement) {
        JsonNode params = parse(agreement);
        JsonNode rent = params.get("rent_per_shift");
        if (rent == null || !rent.isNumber()) {
            throw new BadRequestAlertException("SHIFT_RENT agreement is missing rent_per_shift", "compensation", "badparams");
        }
        return rent.decimalValue();
    }

    private JsonNode parse(CompensationAgreement agreement) {
        try {
            return objectMapper.readTree(agreement.getParamsJson() == null ? "{}" : agreement.getParamsJson());
        } catch (Exception e) {
            throw new BadRequestAlertException("Compensation paramsJson is not valid JSON", "compensation", "badparams");
        }
    }

    private static BigDecimal percentageOf(BigDecimal amount, BigDecimal pct) {
        return amount.multiply(pct).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}
