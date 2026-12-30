package com.remotiex.clinicos.service.ex;

import static com.remotiex.clinicos.service.ex.BillingServiceExIT.assertRefused;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.domain.CompensationAgreement;
import com.remotiex.clinicos.domain.LedgerEntry;
import com.remotiex.clinicos.domain.LedgerTransaction;
import com.remotiex.clinicos.domain.enumeration.CompModel;
import com.remotiex.clinicos.domain.enumeration.LedgerAccountType;
import com.remotiex.clinicos.domain.enumeration.MemberStatus;
import com.remotiex.clinicos.domain.enumeration.PaymentMethod;
import com.remotiex.clinicos.service.ex.dto.BillSummaryDtoEx;
import com.remotiex.clinicos.service.ex.dto.SettlementDtoEx;
import com.remotiex.clinicos.service.ex.dto.SettlementDtoEx.SalaryStatusEx;
import com.remotiex.clinicos.web.rest.ex.vm.CompensationVM;
import com.remotiex.clinicos.web.rest.ex.vm.LinePriceVM;
import com.remotiex.clinicos.web.rest.ex.vm.PayoutVM;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;

/** Salary and hybrid pay, from choosing it to the payout. */
class SalaryServiceExIT extends AbstractVisitExIT {

    private static final String SALARY = "{\"monthly\":9000}";
    private static final String HYBRID = "{\"monthly\":3000,\"doctor_pct_above\":{\"threshold\":100,\"pct\":30}}";

    @Autowired
    private SalaryServiceEx salaries;

    @Autowired
    private SettlementServiceEx settlements;

    @Autowired
    private CompensationServiceEx compensation;

    @Autowired
    private StaffServiceEx staff;

    @Autowired
    private ClinicClockEx clock;

    private YearMonth month;

    @BeforeEach
    void noAgreementYet() {
        today = clock.today();
        month = YearMonth.from(today);
        em.createQuery("delete from CompensationAgreement a where a.clinic.id = :c").setParameter("c", clinicId).executeUpdate();
    }

    @Test
    void aFinishedMonthIsPostedOnce() {
        agreement(CompModel.SALARY, SALARY, month.atDay(1), null);
        salaries.accrue(doctor.getId(), month.atEndOfMonth());
        assertThat(owed()).as("the month isn't over").isEqualByComparingTo("0");

        accrueNextMonth();
        accrueNextMonth();
        assertThat(owed()).isEqualByComparingTo("9000");
        assertThat(balance(LedgerAccountType.SALARY_EXPENSE)).isEqualByComparingTo("9000");
        assertThat(balance(LedgerAccountType.CLINIC_REVENUE)).isEqualByComparingTo("0");
        LedgerTransaction posted = em
            .createQuery("select e from LedgerEntry e where e.clinic.id = :c", LedgerEntry.class)
            .setParameter("c", clinicId)
            .getResultList()
            .getFirst()
            .getTransaction();
        assertThat(YearMonth.from(posted.getAt().atZone(clock.zone())))
            .as("dated in the month it pays for")
            .isEqualTo(month);
    }

    @Test
    void monthsThatWereMissedAreCaughtUp() {
        agreement(CompModel.SALARY, SALARY, month.minusMonths(2).atDay(1), null);
        salaries.accrue(doctor.getId(), today);
        assertThat(owed()).isEqualByComparingTo("18000");
    }

    /** Half a month at each salary. */
    @Test
    void aPartOfTheMonthPaysThatPart() {
        YearMonth april = YearMonth.of(month.getMonthValue() > 4 ? month.getYear() : month.getYear() - 1, 4);
        agreement(CompModel.SALARY, SALARY, april.atDay(1), april.atDay(15));
        agreement(CompModel.SALARY, "{\"monthly\":6000}", april.atDay(16), april.atEndOfMonth());
        salaries.accrue(doctor.getId(), april.plusMonths(1).atDay(1));
        assertThat(owed()).as("4500 + 3000").isEqualByComparingTo("7500");
    }

    /** 300 collected, 100 of it under the threshold: 30% of 200 is 60. */
    @Test
    void aHybridDoctorGetsAPercentageAboveTheThreshold() {
        agreement(CompModel.HYBRID, HYBRID, month.atDay(1), null);
        pay("100");
        pay("200", PaymentMethod.INSTAPAY);
        assertLedger("100", "0", "0", "300");
        accrueNextMonth();
        assertThat(owed()).isEqualByComparingTo("3060");
        assertThat(balance(LedgerAccountType.SALARY_EXPENSE)).isEqualByComparingTo("3060");
    }

    @Test
    void aHybridDoctorBelowTheThresholdGetsTheSalaryOnly() {
        agreement(CompModel.HYBRID, HYBRID, month.atDay(1), null);
        correct(pay("300"), "90");
        accrueNextMonth();
        assertThat(owed()).isEqualByComparingTo("3000");
    }

    @Test
    void thePayoutPaysTheOldestMonthFirst() {
        agreement(CompModel.SALARY, SALARY, month.minusMonths(2).atDay(1), null);
        salaries.accrue(doctor.getId(), today);
        PayoutVM payout = new PayoutVM();
        payout.setFromDrawer(false);
        payout.setAmount(new BigDecimal("12000"));
        settlements.payout(clinicId, doctor.getId(), payout);
        em.flush();

        SettlementDtoEx report = settlements.report(clinicId, doctor.getId(), month.atDay(1), today);
        assertThat(report.salaryMonths())
            .extracting(SettlementDtoEx.SalaryMonthDtoEx::month, SettlementDtoEx.SalaryMonthDtoEx::status)
            .containsExactly(
                org.assertj.core.groups.Tuple.tuple(month.minusMonths(1), SalaryStatusEx.PARTLY_PAID),
                org.assertj.core.groups.Tuple.tuple(month.minusMonths(2), SalaryStatusEx.PAID)
            );
    }

    @Test
    void lastMonthsSalaryIsStillOwedThisMonth() {
        agreement(CompModel.SALARY, SALARY, month.minusMonths(1).atDay(1), null);
        salaries.accrue(doctor.getId(), today);
        SettlementDtoEx before = settlements.report(clinicId, doctor.getId(), month.atDay(1), month.atEndOfMonth());
        assertThat(before.net()).isEqualByComparingTo("0");
        assertThat(before.broughtForward()).isEqualByComparingTo("-9000");
        assertThat(before.direction()).isEqualTo("CLINIC_OWES_DOCTOR");
        assertThat(before.amountOwed()).isEqualByComparingTo("9000");

        PayoutVM payout = new PayoutVM();
        payout.setFromDrawer(false);
        payout.setAmount(before.amountOwed());
        settlements.payout(clinicId, doctor.getId(), payout);
        em.flush();
        SettlementDtoEx after = settlements.report(clinicId, doctor.getId(), month.atDay(1), month.atEndOfMonth());
        assertThat(after.direction()).as("not: the doctor owes 9000").isEqualTo("SETTLED");
        assertThat(after.amountOwed()).isEqualByComparingTo("0");
    }

    /** FR-54, unless the owner allows it. */
    @Test
    void aSalariedDoctorDoesNotSeeWhatVisitsBringIn() {
        CompensationAgreement agreement = agreement(CompModel.SALARY, SALARY, month.atDay(1), null);
        Long line = billing.summary(clinicId, bookingId).lines().getFirst().id();
        pay("100");
        signIn(doctor);
        BillSummaryDtoEx bill = billing.summary(clinicId, bookingId);
        assertThat(bill.amountsHidden()).isTrue();
        assertThat(bill.totalDue()).isNull();
        assertThat(bill.totalPaid()).isNull();
        assertThat(bill.payments()).isEmpty();
        assertThat(bill.lines().getFirst().serviceName()).isEqualTo("كشف");
        assertThat(bill.lines().getFirst().net()).isNull();
        assertForbidden(() -> billing.setPrice(clinicId, bookingId, line, new LinePriceVM(BigDecimal.TEN, "x")));

        agreement.setParamsJson("{\"monthly\":9000,\"show_per_visit\":true}");
        em.flush();
        assertThat(billing.summary(clinicId, bookingId).totalDue()).isEqualByComparingTo("300");
    }

    @ParameterizedTest
    @CsvSource(
        delimiter = '|',
        value = {
            "SALARY|{}",
            "SALARY|{\"monthly\":-1}",
            "SALARY|{\"monthly\":\"9000\"}",
            "HYBRID|{\"monthly\":3000}",
            "HYBRID|{\"monthly\":3000,\"doctor_pct_above\":{\"threshold\":100,\"pct\":130}}",
        }
    )
    void incompleteTermsAreRefused(CompModel model, String params) {
        assertRefused("badparams", () -> choose(model, params, today));
    }

    @Test
    void aSalaryCannotReachBackOverMoneyThatWasShared() {
        assertRefused("salarytooearly", () -> choose(CompModel.SALARY, SALARY, month.atDay(1).minusDays(1)));
        agreement(CompModel.PERCENTAGE, "{\"doctor_pct\":60}", month.atDay(1), null);
        pay("300");
        em.flush();
        assertRefused("salarytooearly", () -> choose(CompModel.SALARY, SALARY, shift.getDate()));
        choose(CompModel.SALARY, SALARY, shift.getDate().plusDays(1));
        // And back again, not before the salary's own month.
        assertRefused("salarytooearly", () -> choose(CompModel.PERCENTAGE, "{\"doctor_pct\":60}", month.atDay(1).minusDays(1)));
    }

    @Test
    void someoneDeactivatedStopsEarning() {
        CompensationAgreement agreement = agreement(CompModel.SALARY, SALARY, month.atDay(1), null);
        setStatus(MemberStatus.DEACTIVATED);
        assertThat(agreement.getEffectiveTo()).isEqualTo(today);
        setStatus(MemberStatus.ACTIVE);
        assertThat(agreement.getEffectiveTo()).isNull();
    }

    private void setStatus(MemberStatus status) {
        var vm = new com.remotiex.clinicos.web.rest.ex.vm.StaffStatusVM();
        vm.setStatus(status);
        staff.setStatus(clinicId, doctor.getId(), vm);
    }

    private void choose(CompModel model, String params, LocalDate from) {
        CompensationVM vm = new CompensationVM();
        vm.setModel(model);
        vm.setParamsJson(params);
        vm.setEffectiveFrom(from);
        compensation.create(clinicId, doctor.getId(), vm);
    }

    private void accrueNextMonth() {
        em.flush();
        salaries.accrue(doctor.getId(), month.plusMonths(1).atDay(1));
        em.flush();
    }

    private BigDecimal owed() {
        em.flush();
        return balance(LedgerAccountType.DOCTOR_PAYABLE).negate();
    }

    private CompensationAgreement agreement(CompModel model, String params, LocalDate from, LocalDate to) {
        CompensationAgreement saved = save(
            new CompensationAgreement()
                .clinic(clinic)
                .doctorMember(doctor)
                .model(model)
                .paramsJson(params)
                .effectiveFrom(from)
                .effectiveTo(to)
        );
        em.flush();
        return saved;
    }
}
