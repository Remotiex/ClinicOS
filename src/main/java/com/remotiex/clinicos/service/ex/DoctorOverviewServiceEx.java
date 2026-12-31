package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.enumeration.LedgerAccountType;
import com.remotiex.clinicos.domain.enumeration.MemberStatus;
import com.remotiex.clinicos.domain.enumeration.ShiftStatus;
import com.remotiex.clinicos.domain.enumeration.TransactionKind;
import com.remotiex.clinicos.repository.ex.ClinicMemberRepositoryEx;
import com.remotiex.clinicos.repository.ex.LedgerEntryRepositoryEx;
import com.remotiex.clinicos.service.ex.dto.DoctorOverviewDtoEx;
import com.remotiex.clinicos.service.ex.dto.DoctorOverviewDtoEx.EarningsDtoEx;
import com.remotiex.clinicos.service.ex.dto.DoctorOverviewDtoEx.ShiftDtoEx;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** FR-50: a doctor who works in several clinics sees the coming week and what each clinic owes, in one place. */
@Service
@Transactional
public class DoctorOverviewServiceEx {

    private static final int DAYS = 7;

    /** Money that settles earnings instead of being earned. */
    private static final Set<TransactionKind> NOT_EARNED = Set.of(TransactionKind.SETTLEMENT_PAYOUT, TransactionKind.SHIFT_RENT_ACCRUAL);

    private final TenantContextEx tenant;
    private final ClinicMemberRepositoryEx members;
    private final ShiftInstanceServiceEx shifts;
    private final LedgerAccountProvisionerEx accounts;
    private final LedgerEntryRepositoryEx entries;
    private final ClinicClockEx clock;

    public DoctorOverviewServiceEx(
        TenantContextEx tenant,
        ClinicMemberRepositoryEx members,
        ShiftInstanceServiceEx shifts,
        LedgerAccountProvisionerEx accounts,
        LedgerEntryRepositoryEx entries,
        ClinicClockEx clock
    ) {
        this.tenant = tenant;
        this.members = members;
        this.shifts = shifts;
        this.accounts = accounts;
        this.entries = entries;
        this.clock = clock;
    }

    public DoctorOverviewDtoEx overview() {
        LocalDate today = clock.today();
        List<ShiftDtoEx> week = new ArrayList<>();
        List<EarningsDtoEx> earnings = new ArrayList<>();
        for (ClinicMember member : members.findByUserProfile_IdOrderByIdAsc(tenant.currentProfile().getId())) {
            if (!DoctorRulesEx.isDoctor(member) || member.getStatus() != MemberStatus.ACTIVE) {
                continue;
            }
            Long clinicId = member.getClinic().getId();
            String clinicName = member.getClinic().getName();
            shifts
                .listRange(clinicId, today, today.plusDays(DAYS - 1L))
                .stream()
                .filter(s -> member.getId().equals(s.doctorMemberId()) && s.status() != ShiftStatus.CANCELLED)
                .map(s -> new ShiftDtoEx(s.id(), clinicId, clinicName, s.date(), s.startTime(), s.endTime(), s.booked()))
                .forEach(week::add);
            if (DoctorRulesEx.isPaid(member)) {
                earnings.add(earnings(member, today));
            }
        }
        week.sort(Comparator.comparing(ShiftDtoEx::date).thenComparing(ShiftDtoEx::startTime));
        return new DoctorOverviewDtoEx(week, earnings);
    }

    private EarningsDtoEx earnings(ClinicMember member, LocalDate today) {
        Long clinicId = member.getClinic().getId();
        var from = clock.startOfDay(today.withDayOfMonth(1));
        var to = clock.endOfDayExclusive(today);
        return accounts
            .findDoctorAccount(clinicId, LedgerAccountType.DOCTOR_PAYABLE, member.getId())
            .map(account -> {
                BigDecimal earned = entries
                    .totalsByKindInPeriod(clinicId, account.getId(), from, to)
                    .stream()
                    .filter(t -> !NOT_EARNED.contains(t.getKind()))
                    .map(LedgerEntryRepositoryEx.KindTotal::getTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                // In the ledger, what the clinic owes the doctor is negative.
                BigDecimal owed = entries.balanceOf(clinicId, account.getId());
                return new EarningsDtoEx(clinicId, member.getClinic().getName(), earned.negate(), owed.negate());
            })
            .orElseGet(() -> new EarningsDtoEx(clinicId, member.getClinic().getName(), BigDecimal.ZERO, BigDecimal.ZERO));
    }
}
