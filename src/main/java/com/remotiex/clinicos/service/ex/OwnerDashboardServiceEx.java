package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.CompensationAgreement;
import com.remotiex.clinicos.domain.DayClose;
import com.remotiex.clinicos.domain.LedgerAccount;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import com.remotiex.clinicos.domain.enumeration.CompModel;
import com.remotiex.clinicos.domain.enumeration.ComplaintStatus;
import com.remotiex.clinicos.domain.enumeration.LedgerAccountType;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.TransactionKind;
import com.remotiex.clinicos.repository.ex.BookingRepositoryEx;
import com.remotiex.clinicos.repository.ex.ClinicMemberRepositoryEx;
import com.remotiex.clinicos.repository.ex.CompensationAgreementRepositoryEx;
import com.remotiex.clinicos.repository.ex.DayCloseRepositoryEx;
import com.remotiex.clinicos.repository.ex.LedgerEntryRepositoryEx;
import com.remotiex.clinicos.repository.ex.LedgerTransactionRepositoryEx;
import com.remotiex.clinicos.repository.ex.PaymentComplaintRepositoryEx;
import com.remotiex.clinicos.repository.ex.PaymentRepositoryEx;
import com.remotiex.clinicos.service.ex.dto.OwnerDashboardDtoEx;
import com.remotiex.clinicos.service.ex.dto.OwnerDashboardDtoEx.DayCloseDiscrepancyDtoEx;
import com.remotiex.clinicos.service.ex.dto.OwnerDashboardDtoEx.DoctorSeriesDtoEx;
import com.remotiex.clinicos.service.ex.dto.OwnerDashboardDtoEx.MethodTotalDtoEx;
import com.remotiex.clinicos.service.ex.dto.OwnerDashboardDtoEx.ReceptionistComplaintCountDtoEx;
import com.remotiex.clinicos.service.ex.dto.OwnerDashboardDtoEx.RentDueDtoEx;
import com.remotiex.clinicos.service.ex.util.OwnerDashboardSeriesMergeEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The owner's clinic P&amp;L layer (F1: FR-22, FR-51). A pure read model — every figure is a query over
 * data that {@code PaymentServiceEx}/{@code DayCloseServiceEx}/{@code ComplaintServiceEx}/
 * {@code SettlementServiceEx} already write correctly; nothing here posts to the ledger.
 *
 * <p>Two anchoring conventions, deliberately different, both inherited from existing code:
 * <ul>
 *   <li>Visit-shaped metrics (visits, no-shows, per-doctor series, payment-method mix, complaints per
 *       receptionist) bucket by {@code ShiftInstance.date} — already a clinic-local {@code LocalDate},
 *       same as {@code DayCloseServiceEx}.</li>
 *   <li>Clinic-wide ledger totals (revenue, override count) bucket by {@code Instant} via
 *       {@link ClinicClockEx}, same as {@code SettlementServiceEx}/{@code DayCloseServiceEx}.</li>
 * </ul>
 */
@Service
@Transactional(readOnly = true)
public class OwnerDashboardServiceEx {

    private final TenantContextEx tenant;
    private final ClinicMemberRepositoryEx clinicMemberRepositoryEx;
    private final BookingRepositoryEx bookingRepositoryEx;
    private final PaymentRepositoryEx paymentRepositoryEx;
    private final LedgerEntryRepositoryEx entryRepositoryEx;
    private final LedgerTransactionRepositoryEx transactionRepositoryEx;
    private final LedgerAccountProvisionerEx accounts;
    private final CompensationAgreementRepositoryEx compensationAgreementRepositoryEx;
    private final DayCloseRepositoryEx dayCloseRepositoryEx;
    private final PaymentComplaintRepositoryEx complaintRepositoryEx;
    private final ClinicClockEx clock;

    public OwnerDashboardServiceEx(
        TenantContextEx tenant,
        ClinicMemberRepositoryEx clinicMemberRepositoryEx,
        BookingRepositoryEx bookingRepositoryEx,
        PaymentRepositoryEx paymentRepositoryEx,
        LedgerEntryRepositoryEx entryRepositoryEx,
        LedgerTransactionRepositoryEx transactionRepositoryEx,
        LedgerAccountProvisionerEx accounts,
        CompensationAgreementRepositoryEx compensationAgreementRepositoryEx,
        DayCloseRepositoryEx dayCloseRepositoryEx,
        PaymentComplaintRepositoryEx complaintRepositoryEx,
        ClinicClockEx clock
    ) {
        this.tenant = tenant;
        this.clinicMemberRepositoryEx = clinicMemberRepositoryEx;
        this.bookingRepositoryEx = bookingRepositoryEx;
        this.paymentRepositoryEx = paymentRepositoryEx;
        this.entryRepositoryEx = entryRepositoryEx;
        this.transactionRepositoryEx = transactionRepositoryEx;
        this.accounts = accounts;
        this.compensationAgreementRepositoryEx = compensationAgreementRepositoryEx;
        this.dayCloseRepositoryEx = dayCloseRepositoryEx;
        this.complaintRepositoryEx = complaintRepositoryEx;
        this.clock = clock;
    }

    /** OWNER only (FR-51) — strictly more sensitive than a single doctor's own settlement (FR-52). */
    public OwnerDashboardDtoEx dashboard(Long clinicId, LocalDate from, LocalDate to) {
        tenant.requireOwner(clinicId);
        if (from.isAfter(to)) {
            throw new BadRequestAlertException("from must not be after to", "dashboard", "invalidrange");
        }

        Instant fromAt = clock.startOfDay(from);
        Instant toAt = clock.endOfDayExclusive(to);

        BigDecimal clinicRevenue = entryRepositoryEx
            .movementOfTypeInPeriod(clinicId, LedgerAccountType.CLINIC_REVENUE, fromAt, toAt)
            .negate();

        BigDecimal salaries = entryRepositoryEx.movementOfTypeInPeriod(clinicId, LedgerAccountType.SALARY_EXPENSE, fromAt, toAt);

        long visits = bookingRepositoryEx.countByClinic_IdAndStateAndShiftInstance_DateBetween(clinicId, BookingState.DONE, from, to);
        long noShows = bookingRepositoryEx.countByClinic_IdAndStateAndShiftInstance_DateBetween(clinicId, BookingState.NO_SHOW, from, to);
        BigDecimal noShowRate = OwnerDashboardSeriesMergeEx.noShowRate(noShows, visits);

        List<DoctorSeriesDtoEx> byDoctor = byDoctorSeries(clinicId, from, to);
        List<RentDueDtoEx> rentsDue = rentsDue(clinicId);

        List<MethodTotalDtoEx> collectionByMethod = paymentRepositoryEx
            .totalsByMethodInPeriod(clinicId, from, to)
            .stream()
            .map(r -> new MethodTotalDtoEx(r.getMethod(), r.getTotal()))
            .toList();

        List<DayCloseDiscrepancyDtoEx> dayCloseDiscrepancies = dayCloseRepositoryEx
            .findByClinic_IdAndDateBetweenOrderByDateAsc(clinicId, from, to)
            .stream()
            .map(dc -> new DayCloseDiscrepancyDtoEx(dc.getDate(), dc.getExpectedCash(), dc.getCountedCash(), dc.getDiscrepancy()))
            .toList();

        long overrideCount = transactionRepositoryEx.countByClinic_IdAndKindAndAtGreaterThanEqualAndAtLessThan(
            clinicId,
            TransactionKind.OWNER_OVERRIDE,
            fromAt,
            toAt
        );

        long pendingComplaints = complaintRepositoryEx.countByClinic_IdAndStatus(clinicId, ComplaintStatus.OPEN);

        List<ReceptionistComplaintCountDtoEx> complaintsByReceptionist = complaintRepositoryEx
            .complaintCountsByReceptionist(clinicId, from, to)
            .stream()
            .map(r -> new ReceptionistComplaintCountDtoEx(r.getUserProfileId(), r.getFullName(), r.getTotal()))
            .toList();

        return new OwnerDashboardDtoEx(
            from,
            to,
            clinicRevenue,
            salaries,
            visits,
            noShows,
            noShowRate,
            byDoctor,
            rentsDue,
            collectionByMethod,
            dayCloseDiscrepancies,
            overrideCount,
            pendingComplaints,
            complaintsByReceptionist
        );
    }

    /** Per-doctor daily trend — three sparse queries, merged & zero-filled by {@link OwnerDashboardSeriesMergeEx}. */
    private List<DoctorSeriesDtoEx> byDoctorSeries(Long clinicId, LocalDate from, LocalDate to) {
        List<BookingRepositoryEx.DoctorDayCount> visitRows = bookingRepositoryEx.visitsByDoctorAndDate(
            clinicId,
            BookingState.DONE,
            from,
            to
        );
        List<PaymentRepositoryEx.DoctorDayTotal> grossRows = paymentRepositoryEx.grossByDoctorAndDate(clinicId, from, to);
        List<LedgerEntryRepositoryEx.DoctorDayTotal> shareRows = entryRepositoryEx.clinicShareByDoctorAndDate(
            clinicId,
            LedgerAccountType.CLINIC_REVENUE,
            from,
            to
        );

        Set<Long> doctorIds = new HashSet<>();
        visitRows.forEach(r -> doctorIds.add(r.getDoctorMemberId()));
        grossRows.forEach(r -> doctorIds.add(r.getDoctorMemberId()));
        shareRows.forEach(r -> doctorIds.add(r.getDoctorMemberId()));

        Map<Long, String> names = new HashMap<>();
        if (!doctorIds.isEmpty()) {
            for (ClinicMember m : clinicMemberRepositoryEx.findByIdInAndClinic_Id(doctorIds, clinicId)) {
                names.put(m.getId(), m.getUserProfile() != null ? m.getUserProfile().getFullName() : null);
            }
        }

        return OwnerDashboardSeriesMergeEx.merge(
            from,
            to,
            visitRows
                .stream()
                .map(r -> new OwnerDashboardSeriesMergeEx.DoctorDayCount(r.getDoctorMemberId(), r.getDate(), r.getTotal()))
                .toList(),
            grossRows
                .stream()
                .map(r -> new OwnerDashboardSeriesMergeEx.DoctorDayAmount(r.getDoctorMemberId(), r.getDate(), r.getTotal()))
                .toList(),
            // CLINIC_REVENUE entries are negative when the clinic earns — negate here, same convention as clinicRevenue above.
            shareRows
                .stream()
                .map(r -> new OwnerDashboardSeriesMergeEx.DoctorDayAmount(r.getDoctorMemberId(), r.getDate(), r.getTotal().negate()))
                .toList(),
            names::get
        );
    }

    /** SHIFT_RENT doctors' standing DOCTOR_PAYABLE balance — "what's owed right now," not period-filtered. */
    private List<RentDueDtoEx> rentsDue(Long clinicId) {
        List<RentDueDtoEx> result = new ArrayList<>();
        for (ClinicMember doctor : clinicMemberRepositoryEx.findByClinic_IdAndRoleInOrderByIdAsc(clinicId, List.of(MemberRole.DOCTOR))) {
            Optional<CompensationAgreement> agreement =
                compensationAgreementRepositoryEx.findOneByClinic_IdAndDoctorMember_IdAndEffectiveToIsNull(clinicId, doctor.getId());
            if (agreement.isEmpty() || agreement.orElseThrow().getModel() != CompModel.SHIFT_RENT) {
                continue;
            }
            Optional<LedgerAccount> payable = accounts.findDoctorAccount(clinicId, LedgerAccountType.DOCTOR_PAYABLE, doctor.getId());
            BigDecimal balance = payable.map(a -> entryRepositoryEx.balanceOf(clinicId, a.getId())).orElse(BigDecimal.ZERO);
            String name = doctor.getUserProfile() != null ? doctor.getUserProfile().getFullName() : null;
            result.add(new RentDueDtoEx(doctor.getId(), name, balance));
        }
        return result;
    }
}
