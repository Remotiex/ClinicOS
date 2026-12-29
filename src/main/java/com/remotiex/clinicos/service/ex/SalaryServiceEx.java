package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.CompensationAgreement;
import com.remotiex.clinicos.domain.LedgerAccount;
import com.remotiex.clinicos.domain.enumeration.CompModel;
import com.remotiex.clinicos.domain.enumeration.LedgerAccountType;
import com.remotiex.clinicos.domain.enumeration.TransactionKind;
import com.remotiex.clinicos.repository.ex.ClinicMemberRepositoryEx;
import com.remotiex.clinicos.repository.ex.CompensationAgreementRepositoryEx;
import com.remotiex.clinicos.repository.ex.LedgerEntryRepositoryEx;
import com.remotiex.clinicos.repository.ex.LedgerTransactionRepositoryEx;
import com.remotiex.clinicos.service.ex.CompensationAllocatorEx.MonthlyTerms;
import com.remotiex.clinicos.service.ex.LedgerPostingServiceEx.PostingLine;
import com.remotiex.clinicos.service.ex.LedgerPostingServiceEx.PostingRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Salary and hybrid pay, posted once per doctor per finished month:
 * <pre>
 *   DOCTOR_PAYABLE   -(salary + bonus)      the clinic owes the doctor
 *   SALARY_EXPENSE   +(salary + bonus)
 * </pre>
 *
 * <p>A month that is only partly covered pays the salary, and lowers the hybrid threshold, by the days covered. The
 * hybrid bonus is a percentage of what the doctor's patients paid in that month above the threshold, so each pound
 * counts once, in the month it was received.
 */
@Service
@Transactional
public class SalaryServiceEx {

    /** How far back a month that was never posted is still picked up. */
    private static final int CATCH_UP_MONTHS = 12;

    private final ClinicMemberRepositoryEx members;
    private final CompensationAgreementRepositoryEx agreements;
    private final CompensationAllocatorEx allocator;
    private final LedgerTransactionRepositoryEx transactions;
    private final LedgerEntryRepositoryEx entries;
    private final LedgerAccountProvisionerEx accounts;
    private final LedgerPostingServiceEx ledger;
    private final ClinicClockEx clock;

    public SalaryServiceEx(
        ClinicMemberRepositoryEx members,
        CompensationAgreementRepositoryEx agreements,
        CompensationAllocatorEx allocator,
        LedgerTransactionRepositoryEx transactions,
        LedgerEntryRepositoryEx entries,
        LedgerAccountProvisionerEx accounts,
        LedgerPostingServiceEx ledger,
        ClinicClockEx clock
    ) {
        this.members = members;
        this.agreements = agreements;
        this.allocator = allocator;
        this.transactions = transactions;
        this.entries = entries;
        this.accounts = accounts;
        this.ledger = ledger;
        this.clock = clock;
    }

    /** Posts every finished month of this doctor that isn't posted yet. Safe to repeat. */
    public void accrue(Long doctorMemberId, LocalDate today) {
        ClinicMember doctor = members.findById(doctorMemberId).orElseThrow();
        List<CompensationAgreement> newestFirst = agreements.findByClinic_IdAndDoctorMember_IdOrderByEffectiveFromDesc(
            doctor.getClinic().getId(),
            doctorMemberId
        );
        YearMonth current = YearMonth.from(today);
        for (YearMonth month = current.minusMonths(CATCH_UP_MONTHS); month.isBefore(current); month = month.plusMonths(1)) {
            // The unique client id is what makes "once per month" hold when two servers run the job together.
            UUID key = UUID.nameUUIDFromBytes(("salary:" + doctorMemberId + ":" + month).getBytes(StandardCharsets.UTF_8));
            if (transactions.findOneByClientId(key).isEmpty()) {
                post(doctor, newestFirst, month, key);
            }
        }
    }

    private void post(ClinicMember doctor, List<CompensationAgreement> newestFirst, YearMonth month, UUID key) {
        Clinic clinic = doctor.getClinic();
        BigDecimal salary = BigDecimal.ZERO;
        BigDecimal bonus = BigDecimal.ZERO;
        for (var covered : daysByAgreement(newestFirst, month).entrySet()) {
            CompensationAgreement agreement = covered.getKey();
            MonthlyTerms terms = allocator.monthlyTerms(agreement);
            BigDecimal days = BigDecimal.valueOf(covered.getValue());
            BigDecimal ofDays = BigDecimal.valueOf(month.lengthOfMonth());
            salary = salary.add(terms.monthly().multiply(days).divide(ofDays, 2, RoundingMode.HALF_UP));
            if (agreement.getModel() == CompModel.HYBRID) {
                BigDecimal threshold = terms.threshold().multiply(days).divide(ofDays, 2, RoundingMode.HALF_UP);
                BigDecimal above = collected(doctor, agreement, month).subtract(threshold).max(BigDecimal.ZERO);
                bonus = bonus.add(above.multiply(terms.pct()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
            }
        }
        BigDecimal total = salary.add(bonus);
        if (total.signum() == 0) {
            return;
        }

        LedgerAccount payable = accounts.doctorAccount(clinic, LedgerAccountType.DOCTOR_PAYABLE, doctor);
        List<PostingLine> lines = new ArrayList<>();
        if (salary.signum() > 0) {
            lines.add(new PostingLine(payable, salary.negate(), "salary " + month));
        }
        if (bonus.signum() > 0) {
            lines.add(new PostingLine(payable, bonus.negate(), "bonus " + month));
        }
        lines.add(new PostingLine(accounts.clinicAccount(clinic, LedgerAccountType.SALARY_EXPENSE), total, "salary " + month));
        // Dated in the month it pays for, so that month's settlement has it.
        var lastMoment = clock.endOfDayExclusive(month.atEndOfMonth()).minusSeconds(1);
        ledger.post(new PostingRequest(clinic, TransactionKind.SALARY_ACCRUAL, lines, null, null, null, null, key, lastMoment));
    }

    /** How many days of the month each salary or hybrid agreement was in force. */
    private static Map<CompensationAgreement, Integer> daysByAgreement(List<CompensationAgreement> newestFirst, YearMonth month) {
        Map<CompensationAgreement, Integer> days = new LinkedHashMap<>();
        for (int day = 1; day <= month.lengthOfMonth(); day++) {
            CompensationAllocatorEx.pick(newestFirst, month.atDay(day))
                .filter(a -> CompensationAllocatorEx.isMonthly(a.getModel()))
                .ifPresent(a -> days.merge(a, 1, Integer::sum));
        }
        return days;
    }

    /** What this doctor's patients paid during the month, for visits under this agreement. */
    private BigDecimal collected(ClinicMember doctor, CompensationAgreement agreement, YearMonth month) {
        return entries.collectedForDoctor(
            doctor.getClinic().getId(),
            doctor.getId(),
            List.of(LedgerAccountType.CLINIC_CASH, LedgerAccountType.CLINIC_BANK),
            clock.startOfDay(month.atDay(1)),
            clock.endOfDayExclusive(month.atEndOfMonth()),
            agreement.getEffectiveFrom(),
            agreement.getEffectiveTo()
        );
    }
}
