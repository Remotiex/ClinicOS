package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.PatientProfile;
import com.remotiex.clinicos.domain.ServiceItem;
import com.remotiex.clinicos.domain.ShiftInstance;
import com.remotiex.clinicos.domain.ShiftTemplate;
import com.remotiex.clinicos.domain.enumeration.ActorKind;
import com.remotiex.clinicos.domain.enumeration.BookingMode;
import com.remotiex.clinicos.domain.enumeration.BookingSource;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.ServiceKind;
import com.remotiex.clinicos.domain.enumeration.ShiftStatus;
import com.remotiex.clinicos.repository.ex.BookingRepositoryEx;
import com.remotiex.clinicos.repository.ex.PatientProfileRepositoryEx;
import com.remotiex.clinicos.repository.ex.ServiceItemRepositoryEx;
import com.remotiex.clinicos.repository.ex.ShiftInstanceRepositoryEx;
import com.remotiex.clinicos.service.ex.dto.BookingDtoEx;
import com.remotiex.clinicos.service.ex.mapper.OpsMapperEx;
import com.remotiex.clinicos.service.ex.util.BookingStateMachineEx;
import com.remotiex.clinicos.service.ex.util.SlotUtilEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.CreateBookingVM;
import java.math.BigDecimal;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Booking the desk flow (FR-05, ≤15s): phone → profile → shift → visit type → number.
 *
 * <p>The queue number is claimed with a single atomic UPDATE (FR-48), so simultaneous bookings of the
 * last slot across ALL channels result in exactly one winner; the loser is told the shift is full and
 * is offered the waitlist.
 */
@Service
@Transactional
public class BookingServiceEx {

    private static final Logger LOG = LoggerFactory.getLogger(BookingServiceEx.class);

    private final TenantContextEx tenant;
    private final ShiftInstanceRepositoryEx shiftInstanceRepositoryEx;
    private final PatientProfileRepositoryEx patientProfileRepositoryEx;
    private final ServiceItemRepositoryEx serviceItemRepositoryEx;
    private final BookingRepositoryEx bookingRepositoryEx;
    private final BookingEventRecorderEx events;
    private final BillingServiceEx billing;
    private final WaitlistServiceEx waitlist;

    public BookingServiceEx(
        TenantContextEx tenant,
        ShiftInstanceRepositoryEx shiftInstanceRepositoryEx,
        PatientProfileRepositoryEx patientProfileRepositoryEx,
        ServiceItemRepositoryEx serviceItemRepositoryEx,
        BookingRepositoryEx bookingRepositoryEx,
        BookingEventRecorderEx events,
        BillingServiceEx billing,
        WaitlistServiceEx waitlist
    ) {
        this.waitlist = waitlist;
        this.tenant = tenant;
        this.shiftInstanceRepositoryEx = shiftInstanceRepositoryEx;
        this.patientProfileRepositoryEx = patientProfileRepositoryEx;
        this.serviceItemRepositoryEx = serviceItemRepositoryEx;
        this.bookingRepositoryEx = bookingRepositoryEx;
        this.events = events;
        this.billing = billing;
    }

    public BookingDtoEx create(Long clinicId, CreateBookingVM vm) {
        ClinicMember actor = tenant.requireMember(clinicId, MemberRole.OWNER, MemberRole.RECEPTIONIST);

        // Offline idempotency: replaying the same clientId returns the original booking, never a second one.
        if (vm.getClientId() != null) {
            var replay = bookingRepositoryEx.findOneByClientId(vm.getClientId());
            if (replay.isPresent()) {
                return OpsMapperEx.forDesk(replay.orElseThrow(), null, null);
            }
        }

        ShiftInstance shift = shiftInstanceRepositoryEx
            .findOneByIdAndClinic_Id(vm.getShiftInstanceId(), clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shift instance not found"));
        if (shift.getStatus() == ShiftStatus.CANCELLED || shift.getStatus() == ShiftStatus.CLOSED) {
            throw new BadRequestAlertException("Shift is " + shift.getStatus(), "booking", "shiftnotopen");
        }

        PatientProfile profile = patientProfileRepositoryEx
            .findOneByIdAndClinic_Id(vm.getProfileId(), clinicId)
            .orElseThrow(() -> new BadRequestAlertException("Patient profile not found in this clinic", "booking", "invalidprofile"));

        if (Boolean.TRUE.equals(profile.getAccount().getIsBlocked())) {
            throw new BadRequestAlertException("This phone number is blocked in this clinic", "booking", "patientblocked");
        }

        // FR-09 duplicate protection: same person, same shift, still live.
        boolean duplicate = bookingRepositoryEx.existsByShiftInstance_IdAndProfile_IdAndStateIn(
            shift.getId(),
            profile.getId(),
            BookingStateMachineEx.liveStates()
        );
        if (duplicate && !Boolean.TRUE.equals(vm.getAllowDuplicate())) {
            throw new BadRequestAlertException("This patient already has a live booking in this shift", "booking", "duplicatebooking");
        }

        ServiceItem visitType = null;
        if (vm.getVisitTypeServiceId() != null) {
            visitType = serviceItemRepositoryEx
                .findOneByIdAndClinic_Id(vm.getVisitTypeServiceId(), clinicId)
                .orElseThrow(() -> new BadRequestAlertException("Service not found in this clinic", "booking", "invalidservice"));
        }

        // FR-04: an استشارة links back to the كشف it follows from — and it must be the SAME patient.
        Booking parent = null;
        if (vm.getParentBookingId() != null) {
            parent = bookingRepositoryEx
                .findOneByIdAndClinic_Id(vm.getParentBookingId(), clinicId)
                .orElseThrow(() -> new BadRequestAlertException("Parent booking not found in this clinic", "booking", "invalidparent"));
            if (parent.getProfile() == null || !parent.getProfile().getId().equals(profile.getId())) {
                throw new BadRequestAlertException("Parent booking belongs to a different patient", "booking", "parentprofilemismatch");
            }
        }

        boolean overbook = Boolean.TRUE.equals(vm.getIsOverbook());
        BookingMode mode = bookingModeOf(shift);

        // The seat: a sequential نمرة (NUMBER) or a chosen appointment slot (SLOTS). Either way it
        // lands in queueNumber, so unique(shift_instance_id, queue_number) is the DB-level backstop.
        int queueNumber =
            mode == BookingMode.SLOTS
                ? claimSlot(shift, vm.getSlotIndex(), overbook)
                : claimQueueNumber(shift, vm.getSlotIndex(), overbook);

        boolean waited = waitlist.onBooked(shift.getId(), profile.getId());
        BookingSource source = vm.getSource() != null ? vm.getSource() : BookingSource.RECEPTIONIST;

        Booking booking = new Booking()
            .clinic(shift.getClinic())
            .shiftInstance(shift)
            .profile(profile)
            .account(profile.getAccount())
            .visitTypeService(visitType)
            .parentBooking(parent)
            .state(BookingState.CONFIRMED)
            .queueNumber(queueNumber)
            .queuePosition(queueNumber) // position starts equal to the number; skip/return mutate it
            .source(waited ? BookingSource.WAITLIST : source)
            .isOverbook(overbook)
            .isSkipped(false)
            .publicToken(UUID.randomUUID().toString().replace("-", ""))
            .clientId(vm.getClientId());
        try {
            // Flush now: for SLOTS this is what trips unique(shift_instance_id, queue_number) if someone
            // else just took the same time, letting us answer 409 instead of blowing up at commit.
            bookingRepositoryEx.saveAndFlush(booking);
        } catch (DataIntegrityViolationException slotTaken) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "That slot has just been taken — pick another");
        }

        // FR-57 price transparency: bill the chosen visit type immediately, with the price frozen now,
        // so the confirmation can state what the visit costs. Mid-visit additions come later (FR-44).
        if (visitType != null) {
            billing.addLineInternal(booking, visitType, priceFor(visitType, parent, shift), null, null, null, actor.getUserProfile());
        }

        events.record(booking, null, BookingState.CONFIRMED, ActorKind.USER, actor.getUserProfile(), overbook ? "overbook" : "booked");

        LOG.debug("Booked #{} into shift {} (overbook={})", queueNumber, shift.getId(), overbook);
        return OpsMapperEx.forDesk(booking, null, null);
    }

    /**
     * FR-04: an استشارة costs its follow-up price while the visit falls inside the window after a completed
     * كشف. No window means no time limit. Everything else costs the normal price.
     */
    static BigDecimal priceFor(ServiceItem service, Booking parent, ShiftInstance shift) {
        boolean followsAnExam =
            service.getKind() == ServiceKind.ESTESHARA &&
            parent != null &&
            parent.getState() == BookingState.DONE &&
            parent.getVisitTypeService() != null &&
            parent.getVisitTypeService().getKind() == ServiceKind.KASHF;
        if (!followsAnExam || service.getFollowupPrice() == null) {
            return service.getPrice();
        }
        Integer window = service.getFollowupWindowDays();
        boolean inWindow = window == null || !shift.getDate().isAfter(parent.getShiftInstance().getDate().plusDays(window));
        return inWindow ? service.getFollowupPrice() : service.getPrice();
    }

    /** A shift's booking mode comes from its template; ad-hoc instances default to NUMBER. */
    static BookingMode bookingModeOf(ShiftInstance shift) {
        ShiftTemplate template = shift.getTemplate();
        return template != null && template.getBookingMode() != null ? template.getBookingMode() : BookingMode.NUMBER;
    }

    /**
     * NUMBER mode (نمرة): atomic, race-free sequential assignment. The UPDATE holds the row lock until
     * commit, so reading the counter back inside this same transaction yields exactly the number we
     * claimed.
     *
     * <p>The counter dispenses numbers; capacity is enforced against <i>live seats</i>. So a cancelled
     * booking frees its seat for the next patient but does NOT donate its number — the next patient
     * gets a fresh نمرة. Numbers therefore have gaps (7 cancelled ⇒ nobody is 7) and can run past
     * capacity (a cap-20 shift with 3 cancellations issues #21, #22, #23). Both are intended: it is a
     * paper ticket roll, not a seat map.
     */
    private int claimQueueNumber(ShiftInstance shift, Integer slotIndex, boolean overbook) {
        if (slotIndex != null) {
            throw new BadRequestAlertException(
                "This shift is number-based (نمرة) — the server assigns the number; do not send slotIndex",
                "booking",
                "slotnotsupported"
            );
        }
        Long shiftInstanceId = shift.getId();
        int claimed = overbook
            ? shiftInstanceRepositoryEx.claimQueueNumberOverbook(shiftInstanceId)
            : shiftInstanceRepositoryEx.claimQueueNumberWithinCapacity(shiftInstanceId, BookingStateMachineEx.seatConsumingStateNames());

        if (claimed == 0) {
            // 0 rows updated ⇒ live seats >= capacity ⇒ genuinely full (not merely "counter ran out").
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Shift is full — offer the waitlist");
        }
        Integer next = shiftInstanceRepositoryEx.readNextQueueNumber(shiftInstanceId);
        if (next == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Shift instance not found");
        }
        return next - 1;
    }

    /**
     * SLOTS mode (FR-03): the patient CHOOSES a time, so there is no counter to increment — the slot
     * index itself is the seat.
     *
     * <p>Concurrency is handled by the database, not by us: the slot index is written to
     * {@code queueNumber}, and {@code unique(shift_instance_id, queue_number)} means two receptionists
     * racing for 11:30 produce exactly one winner; the loser's INSERT violates the index and we turn
     * that into a {@code 409}. Same guarantee as the atomic counter, obtained for free.
     */
    private int claimSlot(ShiftInstance shift, Integer slotIndex, boolean overbook) {
        if (slotIndex == null) {
            throw new BadRequestAlertException(
                "This shift is time-slotted — pick a slot (see GET /shift-instances/{id}/slots) and send slotIndex",
                "booking",
                "slotrequired"
            );
        }
        if (overbook) {
            // A slot is a fixed time held by exactly one patient; there is no "beyond capacity" seat to
            // create. Overbooking a slotted shift would mean double-booking a time, which the unique
            // index forbids outright — so say so plainly rather than failing obscurely later.
            throw new BadRequestAlertException(
                "Overbooking is not possible on a time-slotted shift — a slot holds one patient",
                "booking",
                "overbooknotsupportedforslots"
            );
        }
        // Validates 1 <= slotIndex <= capacity and that the shift is actually slottable.
        SlotUtilEx.slotAt(shift.getStartTime(), shift.getEndTime(), shift.getCapacity(), slotIndex);
        return slotIndex;
    }
}
