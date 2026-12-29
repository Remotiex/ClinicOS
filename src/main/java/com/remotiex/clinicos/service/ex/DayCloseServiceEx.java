package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.CompensationAgreement;
import com.remotiex.clinicos.domain.DayClose;
import com.remotiex.clinicos.domain.LedgerAccount;
import com.remotiex.clinicos.domain.ShiftInstance;
import com.remotiex.clinicos.domain.enumeration.ActorKind;
import com.remotiex.clinicos.domain.enumeration.BookingMode;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import com.remotiex.clinicos.domain.enumeration.CompModel;
import com.remotiex.clinicos.domain.enumeration.LedgerAccountType;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.ShiftStatus;
import com.remotiex.clinicos.domain.enumeration.TransactionKind;
import com.remotiex.clinicos.repository.ex.BookingRepositoryEx;
import com.remotiex.clinicos.repository.ex.ClinicRepositoryEx;
import com.remotiex.clinicos.repository.ex.DayCloseRepositoryEx;
import com.remotiex.clinicos.repository.ex.LedgerEntryRepositoryEx;
import com.remotiex.clinicos.repository.ex.ShiftInstanceDayRepositoryEx;
import com.remotiex.clinicos.service.ex.LedgerPostingServiceEx.PostingLine;
import com.remotiex.clinicos.service.ex.LedgerPostingServiceEx.PostingRequest;
import com.remotiex.clinicos.service.ex.dto.DayCloseDtoEx;
import com.remotiex.clinicos.service.ex.dto.DayClosePreviewDtoEx;
import com.remotiex.clinicos.service.ex.dto.DayClosePreviewDtoEx.NotArrivedDtoEx;
import com.remotiex.clinicos.service.ex.util.BookingStateMachineEx;
import com.remotiex.clinicos.service.ex.util.SlotUtilEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.DayCloseVM;
import com.remotiex.clinicos.web.rest.ex.vm.NoShowsVM;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * End-of-day close (FR-20).
 *
 * <p>Three things happen, in order:
 * <ol>
 *   <li><b>Shift rent accrues</b> for every renting doctor who worked that day (FR-53) —
 *       {@code DOCTOR_PAYABLE +rent | RENT_INCOME -rent}. This is what makes the rent settlement
 *       bidirectional.</li>
 *   <li><b>Cash is reconciled:</b> counted drawer vs. the day's CLINIC_CASH movement, which leaves out
 *       transfers, wallet and card payments. The discrepancy is
 *       stored and flagged to the owner — never silently swallowed.</li>
 *   <li>The day's shifts are CLOSED.</li>
 * </ol>
 *
 * <p>A clinic-day closes at most once (unique(clinic_id, date)), so rent can't be accrued twice.
 */
@Service
@Transactional
public class DayCloseServiceEx {

    private static final MemberRole[] DESK = { MemberRole.OWNER, MemberRole.RECEPTIONIST };

    private final TenantContextEx tenant;
    private final ClinicRepositoryEx clinicRepositoryEx;
    private final DayCloseRepositoryEx dayCloseRepositoryEx;
    private final ShiftInstanceDayRepositoryEx shiftInstanceDayRepositoryEx;
    private final LedgerEntryRepositoryEx entryRepositoryEx;
    private final LedgerAccountProvisionerEx accounts;
    private final LedgerPostingServiceEx ledger;
    private final CompensationAllocatorEx allocator;
    private final AuditLogRecorderEx audit;
    private final ClinicClockEx clock;
    private final BookingRepositoryEx bookings;
    private final BookingEventRecorderEx events;

    public DayCloseServiceEx(
        TenantContextEx tenant,
        ClinicRepositoryEx clinicRepositoryEx,
        DayCloseRepositoryEx dayCloseRepositoryEx,
        ShiftInstanceDayRepositoryEx shiftInstanceDayRepositoryEx,
        LedgerEntryRepositoryEx entryRepositoryEx,
        LedgerAccountProvisionerEx accounts,
        LedgerPostingServiceEx ledger,
        CompensationAllocatorEx allocator,
        AuditLogRecorderEx audit,
        ClinicClockEx clock,
        BookingRepositoryEx bookings,
        BookingEventRecorderEx events
    ) {
        this.tenant = tenant;
        this.clinicRepositoryEx = clinicRepositoryEx;
        this.dayCloseRepositoryEx = dayCloseRepositoryEx;
        this.shiftInstanceDayRepositoryEx = shiftInstanceDayRepositoryEx;
        this.entryRepositoryEx = entryRepositoryEx;
        this.accounts = accounts;
        this.ledger = ledger;
        this.allocator = allocator;
        this.audit = audit;
        this.clock = clock;
        this.bookings = bookings;
        this.events = events;
    }

    @Transactional(readOnly = true)
    public Optional<DayCloseDtoEx> get(Long clinicId, LocalDate date) {
        tenant.requireMember(clinicId, DESK);
        return dayCloseRepositoryEx.findOneByClinic_IdAndDate(clinicId, date).map(dc -> toDto(dc, 0, 0));
    }

    /**
     * S-07: what closing WOULD produce. Writes nothing — no rent accrues, no shift closes, no DayClose
     * row — so the receptionist can see the expected cash (and therefore the discrepancy) before
     * committing, and can call this repeatedly.
     */
    @Transactional(readOnly = true)
    public DayClosePreviewDtoEx preview(Long clinicId, LocalDate date) {
        tenant.requireMember(clinicId, DESK);
        boolean alreadyClosed = dayCloseRepositoryEx.findOneByClinic_IdAndDate(clinicId, date).isPresent();

        BigDecimal expected = expectedCash(clinicId, date);

        int shiftsToClose = 0;
        int pendingAccruals = 0;
        for (ShiftInstance shift : shiftInstanceDayRepositoryEx.findByClinic_IdAndDate(clinicId, date)) {
            if (shift.getStatus() == ShiftStatus.CANCELLED) {
                continue;
            }
            shiftsToClose++;
            if (shift.getDoctorMember() != null && rentFor(clinicId, shift).isPresent()) {
                pendingAccruals++;
            }
        }
        return new DayClosePreviewDtoEx(
            date,
            expected,
            alreadyClosed,
            shiftsToClose,
            pendingAccruals,
            notArrived(clinicId, date).stream().map(DayCloseServiceEx::toRow).toList()
        );
    }

    /** Marks the given visits as no-shows, if they are still waiting for the patient to arrive. */
    public DayClosePreviewDtoEx markNoShows(Long clinicId, NoShowsVM vm) {
        ClinicMember actor = tenant.requireMember(clinicId, DESK);
        if (vm.date().isAfter(clock.today())) {
            throw new BadRequestAlertException("This day hasn't come yet", "dayClose", "dayinfuture");
        }
        for (Booking booking : notArrived(clinicId, vm.date())) {
            // Only the ones the desk saw on its screen, so that a booking made since isn't marked by accident.
            if (vm.bookingIds().contains(booking.getId())) {
                BookingStateMachineEx.assertTransition(booking.getState(), BookingState.NO_SHOW);
                booking.setState(BookingState.NO_SHOW);
                events.record(booking, BookingState.CONFIRMED, BookingState.NO_SHOW, ActorKind.USER, actor.getUserProfile(), "day close");
            }
        }
        return preview(clinicId, vm.date());
    }

    private List<Booking> notArrived(Long clinicId, LocalDate date) {
        return bookings.findNotArrived(clinicId, date, BookingState.CONFIRMED);
    }

    private static NotArrivedDtoEx toRow(Booking b) {
        ShiftInstance shift = b.getShiftInstance();
        boolean slots = BookingServiceEx.bookingModeOf(shift) == BookingMode.SLOTS;
        return new NotArrivedDtoEx(
            b.getId(),
            b.getProfile().getFullName(),
            shift.getDoctorMember() != null ? shift.getDoctorMember().getUserProfile().getFullName() : null,
            slots ? null : b.getQueueNumber(),
            slots && b.getQueueNumber() != null
                ? SlotUtilEx.slotAt(shift.getStartTime(), shift.getEndTime(), shift.getCapacity(), b.getQueueNumber()).startTime()
                : shift.getStartTime()
        );
    }

    public DayCloseDtoEx close(Long clinicId, DayCloseVM vm) {
        ClinicMember actor = tenant.requireMember(clinicId, DESK);
        LocalDate date = vm.getDate();

        if (dayCloseRepositoryEx.findOneByClinic_IdAndDate(clinicId, date).isPresent()) {
            throw new BadRequestAlertException("This day is already closed", "dayClose", "alreadyclosed");
        }
        Clinic clinic = clinicRepositoryEx
            .findById(clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Clinic not found"));

        List<ShiftInstance> shifts = shiftInstanceDayRepositoryEx.findByClinic_IdAndDate(clinicId, date);

        // 1. Accrue shift rent for renting doctors who worked today.
        int accruals = 0;
        for (ShiftInstance shift : shifts) {
            if (shift.getStatus() == ShiftStatus.CANCELLED || shift.getDoctorMember() == null) {
                continue;
            }
            if (accrueRentIfRenting(clinic, shift, actor)) {
                accruals++;
            }
        }

        // 2. Reconcile the drawer against the day's CLINIC_CASH movement.
        //    NOTE: computed AFTER rent accrual, exactly as the preview does — rent touches
        //    DOCTOR_PAYABLE/RENT_INCOME, not CLINIC_CASH, so the figure matches the preview.
        BigDecimal expected = expectedCash(clinicId, date);
        BigDecimal discrepancy = vm.getCountedCash().subtract(expected);

        DayClose dayClose = new DayClose()
            .clinic(clinic)
            .date(date)
            .expectedCash(expected)
            .countedCash(vm.getCountedCash())
            .discrepancy(discrepancy)
            .note(vm.getNote())
            .closedBy(actor.getUserProfile());
        dayCloseRepositoryEx.save(dayClose);

        // 3. Close the day's shifts.
        int closed = 0;
        for (ShiftInstance shift : shifts) {
            if (shift.getStatus() != ShiftStatus.CANCELLED) {
                shift.setStatus(ShiftStatus.CLOSED);
                shiftInstanceDayRepositoryEx.save(shift);
                closed++;
            }
        }

        audit.record(
            clinic,
            actor.getUserProfile(),
            "DayClose",
            dayClose.getId(),
            "CLOSE",
            null,
            "expected=" + expected + "; counted=" + vm.getCountedCash() + "; discrepancy=" + discrepancy
        );
        return toDto(dayClose, closed, accruals);
    }

    /** The day's CLINIC_CASH movement, from the ledger. Used identically by preview and close. */
    private BigDecimal expectedCash(Long clinicId, LocalDate date) {
        // Clinic-local day, NOT UTC — see ClinicClockEx. Cash taken at 01:00 Cairo belongs to THIS day.
        Instant from = clock.startOfDay(date);
        Instant to = clock.endOfDayExclusive(date);
        return entryRepositoryEx.movementOfTypeInPeriod(clinicId, LedgerAccountType.CLINIC_CASH, from, to);
    }

    /** The rent this shift would accrue, if its doctor rents the room that day. Read-only. */
    private Optional<BigDecimal> rentFor(Long clinicId, ShiftInstance shift) {
        CompensationAgreement agreement;
        try {
            agreement = allocator.effectiveOn(clinicId, shift.getDoctorMember().getId(), shift.getDate());
        } catch (BadRequestAlertException noAgreement) {
            return Optional.empty(); // no agreement that day ⇒ nothing to accrue
        }
        if (agreement.getModel() != CompModel.SHIFT_RENT) {
            return Optional.empty();
        }
        BigDecimal rent = allocator.rentPerShift(agreement);
        return rent.compareTo(BigDecimal.ZERO) == 0 ? Optional.empty() : Optional.of(rent);
    }

    /** {@code DOCTOR_PAYABLE +rent | RENT_INCOME -rent} — the doctor owes the clinic for using the room. */
    private boolean accrueRentIfRenting(Clinic clinic, ShiftInstance shift, ClinicMember actor) {
        Optional<BigDecimal> maybeRent = rentFor(clinic.getId(), shift);
        if (maybeRent.isEmpty()) {
            return false;
        }
        BigDecimal rent = maybeRent.orElseThrow();

        LedgerAccount payable = accounts.doctorAccount(clinic, LedgerAccountType.DOCTOR_PAYABLE, shift.getDoctorMember());
        LedgerAccount rentIncome = accounts.clinicAccount(clinic, LedgerAccountType.RENT_INCOME);
        ledger.post(
            new PostingRequest(
                clinic,
                TransactionKind.SHIFT_RENT_ACCRUAL,
                List.of(
                    new PostingLine(payable, rent, "shift rent " + shift.getDate()),
                    new PostingLine(rentIncome, rent.negate(), "shift rent " + shift.getDate())
                ),
                null,
                shift,
                actor.getUserProfile(),
                null,
                null
            )
        );
        return true;
    }

    private static DayCloseDtoEx toDto(DayClose dc, int shiftsClosed, int rentAccruals) {
        return new DayCloseDtoEx(
            dc.getId(),
            dc.getDate(),
            dc.getExpectedCash(),
            dc.getCountedCash(),
            dc.getDiscrepancy(),
            dc.getNote(),
            shiftsClosed,
            rentAccruals
        );
    }
}
