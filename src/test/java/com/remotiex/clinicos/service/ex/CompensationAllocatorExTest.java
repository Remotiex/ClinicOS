package com.remotiex.clinicos.service.ex;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.remotiex.clinicos.domain.BookingLine;
import com.remotiex.clinicos.domain.CompensationAgreement;
import com.remotiex.clinicos.domain.ServiceItem;
import com.remotiex.clinicos.domain.enumeration.CollectionBy;
import com.remotiex.clinicos.domain.enumeration.CompModel;
import com.remotiex.clinicos.domain.enumeration.ServiceKind;
import com.remotiex.clinicos.repository.ex.CompensationAgreementRepositoryEx;
import com.remotiex.clinicos.service.ex.CompensationAllocatorEx.Split;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

/**
 * The settlement number is the product's core promise, so the split rules are pinned here.
 *
 * <p>The headline case is {@link #fileFeeDoesNotRideInsideTheKashfSplit()} — the bug this suite exists
 * to prevent regressing (FR-64).
 */
class CompensationAllocatorExTest {

    private static final Long CLINIC = 1L;
    private static final Long DOCTOR = 2L;
    private static final LocalDate VISIT_DATE = LocalDate.of(2026, 7, 14);

    private CompensationAgreementRepositoryEx agreements;
    private CompensationAllocatorEx allocator;

    @BeforeEach
    void setUp() {
        agreements = Mockito.mock(CompensationAgreementRepositoryEx.class);
        allocator = new CompensationAllocatorEx(agreements, new ObjectMapper());
    }

    // --- helpers ---------------------------------------------------------------------------------

    private void givenAgreement(CompModel model, String paramsJson) {
        givenAgreement(model, paramsJson, null);
    }

    private void givenAgreement(CompModel model, String paramsJson, CollectionBy collectionBy) {
        CompensationAgreement agreement = new CompensationAgreement()
            .model(model)
            .paramsJson(paramsJson)
            .collectionBy(collectionBy)
            .effectiveFrom(VISIT_DATE.minusMonths(1))
            .effectiveTo(null);
        when(agreements.findByClinic_IdAndDoctorMember_IdOrderByEffectiveFromDesc(any(), any())).thenReturn(List.of(agreement));
    }

    private static BookingLine line(ServiceKind kind, String price) {
        return line(kind, price, "0");
    }

    private static BookingLine line(ServiceKind kind, String price, String discount) {
        return new BookingLine()
            .serviceItem(new ServiceItem().kind(kind))
            .priceAtTime(new BigDecimal(price))
            .discount(new BigDecimal(discount));
    }

    private Split split(BigDecimal amount, List<BookingLine> lines) {
        return allocator.split(CLINIC, DOCTOR, VISIT_DATE, amount, lines);
    }

    // --- the bug this suite exists for -----------------------------------------------------------

    @Test
    @DisplayName("FR-64: the file-opening fee must NOT ride inside the كشف split")
    void fileFeeDoesNotRideInsideTheKashfSplit() {
        givenAgreement(CompModel.PERCENTAGE, "{\"doctor_pct\":60}");

        // كشف 400 (doctor 60%) + فتح ملف 50 (admin fee → 100% clinic), patient pays 450.
        Split split = split(new BigDecimal("450"), List.of(line(ServiceKind.KASHF, "400"), line(ServiceKind.FILE_FEE, "50")));

        // 60% of the كشف only — NOT 60% of 450 (=270), which is what the old lump-sum code produced
        // and what FR-64 explicitly forbids.
        assertThat(split.doctorShare()).isEqualByComparingTo("240.00");
        assertThat(split.clinicShare()).isEqualByComparingTo("210.00");
        assertThat(split.doctorShare()).as("doctor must not receive any part of the file fee").isNotEqualByComparingTo("270.00");
    }

    // --- FR-18: per-visit-type overrides ---------------------------------------------------------

    @Test
    @DisplayName("FR-18: by_kind overrides the base percentage for that service kind")
    void byKindOverridesBasePercentage() {
        givenAgreement(CompModel.PERCENTAGE, "{\"doctor_pct\":60,\"by_kind\":{\"procedure\":70}}");

        Split split = split(new BigDecimal("600"), List.of(line(ServiceKind.KASHF, "400"), line(ServiceKind.PROCEDURE, "200")));

        // كشف 400 × 60% = 240 ; procedure 200 × 70% = 140
        assertThat(split.doctorShare()).isEqualByComparingTo("380.00");
        assertThat(split.clinicShare()).isEqualByComparingTo("220.00");
    }

    @Test
    @DisplayName("by_kind can also override the file fee (a doctor-level fee may split differently)")
    void byKindCanOverrideTheFileFee() {
        givenAgreement(CompModel.PERCENTAGE, "{\"doctor_pct\":60,\"by_kind\":{\"file_fee\":50}}");

        Split split = split(new BigDecimal("450"), List.of(line(ServiceKind.KASHF, "400"), line(ServiceKind.FILE_FEE, "50")));

        // كشف 400 × 60% = 240 ; file fee 50 × 50% = 25
        assertThat(split.doctorShare()).isEqualByComparingTo("265.00");
    }

    // --- the invariant the ledger depends on -----------------------------------------------------

    @Test
    @DisplayName("clinicShare + doctorShare == amount, exactly — the ledger's sum-to-zero depends on it")
    void sharesAlwaysSumToTheExactAmount() {
        givenAgreement(CompModel.PERCENTAGE, "{\"doctor_pct\":33}");

        // Deliberately awkward numbers to force rounding drift.
        BigDecimal amount = new BigDecimal("333.33");
        Split split = split(
            amount,
            List.of(line(ServiceKind.KASHF, "111.11"), line(ServiceKind.ESTESHARA, "77.77"), line(ServiceKind.PROCEDURE, "144.45"))
        );

        assertThat(split.clinicShare().add(split.doctorShare())).isEqualByComparingTo(amount);
    }

    @Test
    @DisplayName("a PARTIAL payment is spread across the lines pro-rata, still respecting per-kind rules")
    void partialPaymentIsSpreadProRata() {
        givenAgreement(CompModel.PERCENTAGE, "{\"doctor_pct\":60}");

        // Bill is 450 (كشف 400 + file fee 50) but the patient only pays 225 — half of everything.
        Split split = split(new BigDecimal("225"), List.of(line(ServiceKind.KASHF, "400"), line(ServiceKind.FILE_FEE, "50")));

        // half the كشف (200) × 60% = 120 ; half the file fee (25) × 0% = 0
        assertThat(split.doctorShare()).isEqualByComparingTo("120.00");
        assertThat(split.clinicShare()).isEqualByComparingTo("105.00");
        assertThat(split.clinicShare().add(split.doctorShare())).isEqualByComparingTo("225");
    }

    @Test
    @DisplayName("a discount reduces the line's net before it is split")
    void discountReducesTheLineNetBeforeSplitting() {
        givenAgreement(CompModel.PERCENTAGE, "{\"doctor_pct\":50}");

        // كشف 400 with a 100 discount ⇒ net 300, patient pays 300.
        Split split = split(new BigDecimal("300"), List.of(line(ServiceKind.KASHF, "400", "100")));

        assertThat(split.doctorShare()).isEqualByComparingTo("150.00");
        assertThat(split.clinicShare()).isEqualByComparingTo("150.00");
    }

    // --- other models ----------------------------------------------------------------------------

    @Test
    @DisplayName("FR-53 SHIFT_RENT: the visit money is 100% the doctor's, whatever the service kind")
    void shiftRentGivesAllVisitMoneyToTheDoctor() {
        givenAgreement(CompModel.SHIFT_RENT, "{\"rent_per_shift\":500}", CollectionBy.CLINIC);

        Split split = split(new BigDecimal("450"), List.of(line(ServiceKind.KASHF, "400"), line(ServiceKind.FILE_FEE, "50")));

        // The clinic earns its money via SHIFT_RENT_ACCRUAL at day-close, not out of the visit.
        assertThat(split.doctorShare()).isEqualByComparingTo("450");
        assertThat(split.clinicShare()).isEqualByComparingTo("0");
    }

    @Test
    @DisplayName("SALARY/HYBRID: a visit's money is the clinic's, because the doctor is paid by the month")
    void monthlyModelsGiveVisitMoneyToTheClinic() {
        givenAgreement(CompModel.SALARY, "{\"monthly\":8000}");
        Split split = split(new BigDecimal("400"), List.of(line(ServiceKind.KASHF, "400")));
        assertThat(split.doctorShare()).isEqualByComparingTo("0");
        assertThat(split.clinicShare()).isEqualByComparingTo("400");
    }

    @Test
    @DisplayName("no agreement effective on the visit date is an error, not a silent zero split")
    void missingAgreementIsRejected() {
        when(agreements.findByClinic_IdAndDoctorMember_IdOrderByEffectiveFromDesc(any(), any())).thenReturn(List.of());

        assertThatThrownBy(() -> split(new BigDecimal("400"), List.of(line(ServiceKind.KASHF, "400"))))
            .isInstanceOf(BadRequestAlertException.class)
            .hasMessageContaining("No compensation agreement");
    }

    @Test
    @DisplayName("the agreement effective on the VISIT date is used — not today's")
    void usesTheAgreementEffectiveOnTheVisitDate() {
        CompensationAgreement old = new CompensationAgreement()
            .model(CompModel.PERCENTAGE)
            .paramsJson("{\"doctor_pct\":50}")
            .effectiveFrom(VISIT_DATE.minusMonths(2))
            .effectiveTo(VISIT_DATE.minusDays(1)); // ended the day before the visit
        CompensationAgreement current = new CompensationAgreement()
            .model(CompModel.PERCENTAGE)
            .paramsJson("{\"doctor_pct\":60}")
            .effectiveFrom(VISIT_DATE) // in force on the visit date
            .effectiveTo(null);
        when(agreements.findByClinic_IdAndDoctorMember_IdOrderByEffectiveFromDesc(any(), any())).thenReturn(List.of(current, old));

        Split split = split(new BigDecimal("400"), List.of(line(ServiceKind.KASHF, "400")));

        assertThat(split.doctorShare()).isEqualByComparingTo("240.00"); // 60%, not the old 50%
    }
}
