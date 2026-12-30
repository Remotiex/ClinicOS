package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.LedgerAccount;
import com.remotiex.clinicos.domain.LedgerEntry;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.domain.enumeration.LedgerAccountType;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.TransactionKind;
import com.remotiex.clinicos.repository.ex.ClinicMemberRepositoryEx;
import com.remotiex.clinicos.repository.ex.ClinicRepositoryEx;
import com.remotiex.clinicos.repository.ex.LedgerEntryRepositoryEx;
import com.remotiex.clinicos.service.ex.LedgerPostingServiceEx.PostingLine;
import com.remotiex.clinicos.service.ex.LedgerPostingServiceEx.PostingRequest;
import com.remotiex.clinicos.service.ex.dto.SettlementDtoEx;
import com.remotiex.clinicos.service.ex.dto.SettlementDtoEx.KindTotalDtoEx;
import com.remotiex.clinicos.service.ex.dto.SettlementDtoEx.SalaryMonthDtoEx;
import com.remotiex.clinicos.service.ex.dto.SettlementDtoEx.SalaryStatusEx;
import com.remotiex.clinicos.service.ex.dto.SettlementDtoEx.SettlementEntryDtoEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.PayoutVM;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Doctor↔owner settlement (FR-21, FR-46, FR-53) — the product's core promise.
 *
 * <p>The number IS the ledger, summarised: it is read from the doctor's DOCTOR_PAYABLE entries, never
 * recomputed from bookings. That's why it always ties out, and why the dispute pack (every contributing
 * entry) can be produced from the same query.
 *
 * <p><b>Bidirectional (FR-53).</b> The sign is the direction: negative ⇒ "ليك عند العيادة" (the clinic
 * owes the doctor); positive ⇒ "العيادة ليها عندك" (the doctor owes the clinic — e.g. rent exceeded his
 * collections).
 */
@Service
@Transactional(readOnly = true)
public class SettlementServiceEx {

    private static final int SALARY_MONTHS = 12;

    private final TenantContextEx tenant;
    private final ClinicRepositoryEx clinicRepositoryEx;
    private final ClinicMemberRepositoryEx clinicMemberRepositoryEx;
    private final LedgerEntryRepositoryEx entryRepositoryEx;
    private final LedgerAccountProvisionerEx accounts;
    private final LedgerPostingServiceEx ledger;
    private final AuditLogRecorderEx audit;
    private final ClinicClockEx clock;

    public SettlementServiceEx(
        TenantContextEx tenant,
        ClinicRepositoryEx clinicRepositoryEx,
        ClinicMemberRepositoryEx clinicMemberRepositoryEx,
        LedgerEntryRepositoryEx entryRepositoryEx,
        LedgerAccountProvisionerEx accounts,
        LedgerPostingServiceEx ledger,
        AuditLogRecorderEx audit,
        ClinicClockEx clock
    ) {
        this.tenant = tenant;
        this.clinicRepositoryEx = clinicRepositoryEx;
        this.clinicMemberRepositoryEx = clinicMemberRepositoryEx;
        this.entryRepositoryEx = entryRepositoryEx;
        this.accounts = accounts;
        this.ledger = ledger;
        this.audit = audit;
        this.clock = clock;
    }

    /**
     * The settlement report + dispute pack. The OWNER may read any doctor's; a DOCTOR may read only his
     * own (FR-52: he never sees clinic totals or another doctor's money).
     */
    public SettlementDtoEx report(Long clinicId, Long doctorMemberId, LocalDate from, LocalDate to) {
        ClinicMember caller = tenant.requireMember(clinicId, MemberRole.OWNER, MemberRole.DOCTOR);
        if (caller.getRole() == MemberRole.DOCTOR && !caller.getId().equals(doctorMemberId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "A doctor may only read their own settlement");
        }

        ClinicMember doctor = requireDoctor(clinicId, doctorMemberId);
        UserProfile doctorProfile = doctor.getUserProfile();
        String doctorName = doctorProfile != null ? doctorProfile.getFullName() : null;

        // A doctor who has never been paid has no DOCTOR_PAYABLE account yet. That is NOT an error —
        // it means no money has moved, so the settlement is simply empty. Crucially we must NOT
        // find-or-create here: this method is read-only, and an INSERT on a read-only connection blows
        // up ("Connection is read-only"), which used to 500 every new doctor's earnings page.
        Optional<LedgerAccount> maybePayable = accounts.findDoctorAccount(clinicId, LedgerAccountType.DOCTOR_PAYABLE, doctorMemberId);
        if (maybePayable.isEmpty()) {
            return new SettlementDtoEx(
                doctorMemberId,
                doctorName,
                from,
                to,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                "SETTLED",
                BigDecimal.ZERO,
                List.of(),
                List.of(),
                List.of()
            );
        }
        LedgerAccount payable = maybePayable.orElseThrow();

        // Clinic-local period boundaries — in UTC, a payment at 01:00 Cairo on the 1st would fall
        // into the PREVIOUS month's settlement.
        Instant fromAt = clock.startOfDay(from);
        Instant toAt = clock.endOfDayExclusive(to);

        List<SettlementEntryDtoEx> entries = entryRepositoryEx
            .entriesInPeriod(clinicId, payable.getId(), fromAt, toAt)
            .stream()
            .map(e ->
                new SettlementEntryDtoEx(
                    e.getId(),
                    e.getTransaction().getId(),
                    e.getTransaction().getKind(),
                    e.getAmount(),
                    e.getMemo(),
                    e.getTransaction().getAt(),
                    e.getTransaction().getBooking() != null ? e.getTransaction().getBooking().getId() : null
                )
            )
            .toList();

        List<KindTotalDtoEx> byKind = entryRepositoryEx
            .totalsByKindInPeriod(clinicId, payable.getId(), fromAt, toAt)
            .stream()
            .map(k -> new KindTotalDtoEx(k.getKind(), k.getTotal()))
            .toList();

        BigDecimal net = entries.stream().map(SettlementEntryDtoEx::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal broughtForward = entryRepositoryEx.balanceBefore(clinicId, payable.getId(), fromAt);
        BigDecimal balance = broughtForward.add(net);
        String direction =
            balance.compareTo(BigDecimal.ZERO) < 0
                ? "CLINIC_OWES_DOCTOR"
                : (balance.compareTo(BigDecimal.ZERO) > 0 ? "DOCTOR_OWES_CLINIC" : "SETTLED");

        return new SettlementDtoEx(
            doctorMemberId,
            doctorName,
            from,
            to,
            net,
            broughtForward,
            direction,
            balance.abs(),
            byKind,
            entries,
            salaryMonths(clinicId, payable)
        );
    }

    private List<SalaryMonthDtoEx> salaryMonths(Long clinicId, LedgerAccount payable) {
        Map<YearMonth, BigDecimal> months = new LinkedHashMap<>();
        for (LedgerEntry e : entryRepositoryEx.findByAccount_IdAndTransaction_KindOrderByTransaction_AtDescIdDesc(
            payable.getId(),
            TransactionKind.SALARY_ACCRUAL
        )) {
            months.merge(YearMonth.from(e.getTransaction().getAt().atZone(clock.zone())), e.getAmount().negate(), BigDecimal::add);
        }
        // What is still owed belongs to the newest months.
        BigDecimal owed = months.isEmpty()
            ? BigDecimal.ZERO
            : entryRepositoryEx.balanceOf(clinicId, payable.getId()).negate().max(BigDecimal.ZERO);
        List<SalaryMonthDtoEx> result = new ArrayList<>();
        for (var month : months.entrySet()) {
            BigDecimal amount = month.getValue();
            SalaryStatusEx status =
                owed.signum() == 0
                    ? SalaryStatusEx.PAID
                    : (owed.compareTo(amount) < 0 ? SalaryStatusEx.PARTLY_PAID : SalaryStatusEx.PENDING);
            owed = owed.subtract(amount).max(BigDecimal.ZERO);
            if (result.size() < SALARY_MONTHS) {
                result.add(new SalaryMonthDtoEx(month.getKey(), amount, status));
            }
        }
        return result;
    }

    /** The owner hands the doctor his money: DOCTOR_PAYABLE +amount | CLINIC_CASH or CLINIC_BANK -amount. */
    @Transactional
    public SettlementDtoEx payout(Long clinicId, Long doctorMemberId, PayoutVM vm) {
        ClinicMember owner = tenant.requireOwner(clinicId);
        ClinicMember doctor = requireDoctor(clinicId, doctorMemberId);
        Clinic clinic = clinicRepositoryEx
            .findById(clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Clinic not found"));

        LedgerAccount payable = accounts.doctorAccount(clinic, LedgerAccountType.DOCTOR_PAYABLE, doctor);
        LedgerAccount money = accounts.moneyAccount(clinic, vm.getFromDrawer());

        ledger.post(
            new PostingRequest(
                clinic,
                TransactionKind.SETTLEMENT_PAYOUT,
                List.of(
                    new PostingLine(payable, vm.getAmount(), "payout" + (vm.getNote() != null ? " — " + vm.getNote() : "")),
                    new PostingLine(money, vm.getAmount().negate(), "payout to doctor " + doctorMemberId)
                ),
                null,
                null,
                owner.getUserProfile(),
                null,
                null
            )
        );

        audit.record(
            clinic,
            owner.getUserProfile(),
            "Settlement",
            doctorMemberId,
            "PAYOUT",
            null,
            "amount=" + vm.getAmount() + "; paidFrom=" + (vm.getFromDrawer() ? "drawer" : "other")
        );
        LocalDate today = clock.today();
        return report(clinicId, doctorMemberId, today.minusMonths(1), today);
    }

    private ClinicMember requireDoctor(Long clinicId, Long doctorMemberId) {
        return clinicMemberRepositoryEx
            .findOneByIdAndClinic_Id(doctorMemberId, clinicId)
            .filter(m -> m.getRole() == MemberRole.DOCTOR)
            .orElseThrow(() -> new BadRequestAlertException("Not a doctor of this clinic", "settlement", "invaliddoctor"));
    }
}
