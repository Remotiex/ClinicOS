package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.PatientProfile;
import com.remotiex.clinicos.domain.ServiceItem;
import com.remotiex.clinicos.domain.ShiftInstance;
import com.remotiex.clinicos.domain.enumeration.ActorKind;
import com.remotiex.clinicos.domain.enumeration.BookingSource;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.ShiftStatus;
import com.remotiex.clinicos.repository.ex.BookingRepositoryEx;
import com.remotiex.clinicos.repository.ex.PatientProfileRepositoryEx;
import com.remotiex.clinicos.repository.ex.ServiceItemRepositoryEx;
import com.remotiex.clinicos.repository.ex.ShiftInstanceRepositoryEx;
import com.remotiex.clinicos.repository.search.BookingSearchRepository;
import com.remotiex.clinicos.service.ex.dto.BookingDtoEx;
import com.remotiex.clinicos.service.ex.mapper.OpsMapperEx;
import com.remotiex.clinicos.service.ex.util.BookingStateMachineEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.CreateBookingVM;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private final BookingSearchRepository bookingSearchRepository;
    private final BookingEventRecorderEx events;
    private final BillingServiceEx billing;
    private final AfterCommitExecutorEx afterCommit;

    public BookingServiceEx(
        TenantContextEx tenant,
        ShiftInstanceRepositoryEx shiftInstanceRepositoryEx,
        PatientProfileRepositoryEx patientProfileRepositoryEx,
        ServiceItemRepositoryEx serviceItemRepositoryEx,
        BookingRepositoryEx bookingRepositoryEx,
        BookingSearchRepository bookingSearchRepository,
        BookingEventRecorderEx events,
        BillingServiceEx billing,
        AfterCommitExecutorEx afterCommit
    ) {
        this.tenant = tenant;
        this.shiftInstanceRepositoryEx = shiftInstanceRepositoryEx;
        this.patientProfileRepositoryEx = patientProfileRepositoryEx;
        this.serviceItemRepositoryEx = serviceItemRepositoryEx;
        this.bookingRepositoryEx = bookingRepositoryEx;
        this.bookingSearchRepository = bookingSearchRepository;
        this.events = events;
        this.billing = billing;
        this.afterCommit = afterCommit;
    }

    public BookingDtoEx create(Long clinicId, CreateBookingVM vm) {
        ClinicMember actor = tenant.requireMember(clinicId, MemberRole.OWNER, MemberRole.RECEPTIONIST);

        // Offline idempotency: replaying the same clientId returns the original booking, never a second one.
        if (vm.getClientId() != null) {
            var replay = bookingRepositoryEx.findOneByClientId(vm.getClientId());
            if (replay.isPresent()) {
                return OpsMapperEx.from(replay.orElseThrow());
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
        int queueNumber = claimQueueNumber(shift.getId(), overbook);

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
            .source(vm.getSource() != null ? vm.getSource() : BookingSource.RECEPTIONIST)
            .isOverbook(overbook)
            .isSkipped(false)
            .clientId(vm.getClientId());
        bookingRepositoryEx.save(booking);

        // FR-57 price transparency: bill the chosen visit type immediately, with the price frozen now,
        // so the confirmation can state what the visit costs. Mid-visit additions come later (FR-44).
        if (visitType != null) {
            billing.addLineInternal(booking, visitType, null, null, null, actor.getUserProfile());
        }

        events.record(booking, null, BookingState.CONFIRMED, ActorKind.USER, actor.getUserProfile(), overbook ? "overbook" : "booked");
        afterCommit.run(() -> bookingSearchRepository.index(booking));

        LOG.debug("Booked #{} into shift {} (overbook={})", queueNumber, shift.getId(), overbook);
        return OpsMapperEx.from(booking);
    }

    /**
     * Atomic, race-free number assignment. The UPDATE holds the row lock until commit, so reading the
     * counter back inside this same transaction yields exactly the number we claimed.
     */
    private int claimQueueNumber(Long shiftInstanceId, boolean overbook) {
        int claimed = overbook
            ? shiftInstanceRepositoryEx.claimQueueNumberOverbook(shiftInstanceId)
            : shiftInstanceRepositoryEx.claimQueueNumberWithinCapacity(shiftInstanceId);

        if (claimed == 0) {
            // 0 rows updated ⇒ next_queue_number > capacity ⇒ the shift is full.
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Shift is full — offer the waitlist");
        }
        Integer next = shiftInstanceRepositoryEx.readNextQueueNumber(shiftInstanceId);
        if (next == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Shift instance not found");
        }
        return next - 1;
    }
}
