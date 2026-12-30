package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.PatientProfile;
import com.remotiex.clinicos.domain.ShiftInstance;
import com.remotiex.clinicos.domain.WaitlistEntry;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.ShiftStatus;
import com.remotiex.clinicos.domain.enumeration.WaitlistStatus;
import com.remotiex.clinicos.repository.ex.BookingRepositoryEx;
import com.remotiex.clinicos.repository.ex.PatientProfileRepositoryEx;
import com.remotiex.clinicos.repository.ex.ShiftInstanceRepositoryEx;
import com.remotiex.clinicos.repository.ex.WaitlistRepositoryEx;
import com.remotiex.clinicos.service.ex.dto.WaitlistEntryDtoEx;
import com.remotiex.clinicos.service.ex.util.BookingStateMachineEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * FR-42: who to call when a full shift gets a free seat. The desk calls them and books as usual; that booking takes
 * the patient off the list by itself.
 */
@Service
@Transactional
public class WaitlistServiceEx {

    private static final MemberRole[] DESK = { MemberRole.OWNER, MemberRole.RECEPTIONIST };

    private final TenantContextEx tenant;
    private final WaitlistRepositoryEx waitlist;
    private final ShiftInstanceRepositoryEx shifts;
    private final PatientProfileRepositoryEx profiles;
    private final BookingRepositoryEx bookings;

    public WaitlistServiceEx(
        TenantContextEx tenant,
        WaitlistRepositoryEx waitlist,
        ShiftInstanceRepositoryEx shifts,
        PatientProfileRepositoryEx profiles,
        BookingRepositoryEx bookings
    ) {
        this.tenant = tenant;
        this.waitlist = waitlist;
        this.shifts = shifts;
        this.profiles = profiles;
        this.bookings = bookings;
    }

    @Transactional(readOnly = true)
    public List<WaitlistEntryDtoEx> list(Long clinicId, Long shiftId) {
        tenant.requireMember(clinicId, DESK);
        shift(clinicId, shiftId);
        return waiting(shiftId);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED) // Reads after the lock must see who joined before us.
    public List<WaitlistEntryDtoEx> join(Long clinicId, Long shiftId, Long profileId) {
        tenant.requireMember(clinicId, DESK);
        shift(clinicId, shiftId);
        ShiftInstance shift = shifts.lock(shiftId);
        if (shift.getStatus() == ShiftStatus.CANCELLED || shift.getStatus() == ShiftStatus.CLOSED) {
            throw refused("Shift is " + shift.getStatus(), "shiftnotopen");
        }
        PatientProfile profile = profiles
            .findOneByIdAndClinic_Id(profileId, clinicId)
            .orElseThrow(() -> refused("Patient profile not found in this clinic", "invalidprofile"));
        if (Boolean.TRUE.equals(profile.getAccount().getIsBlocked())) {
            throw refused("This phone number is blocked in this clinic", "patientblocked");
        }
        if (bookings.existsByShiftInstance_IdAndProfile_IdAndStateIn(shiftId, profileId, BookingStateMachineEx.liveStates())) {
            throw refused("This patient already has a live booking in this shift", "duplicatebooking");
        }
        long seats = bookings
            .countLiveByShiftInstanceIds(List.of(shiftId), BookingStateMachineEx.seatConsumingStates())
            .stream()
            .mapToLong(BookingRepositoryEx.ShiftBookingCount::getTotal)
            .sum();
        if (seats < shift.getCapacity()) {
            throw refused("This shift still has room", "shiftnotfull");
        }

        WaitlistEntry entry = waitlist
            .findFirstByShiftInstance_IdAndProfile_Id(shiftId, profileId)
            .orElseGet(() -> new WaitlistEntry().clinic(shift.getClinic()).shiftInstance(shift).profile(profile));
        if (entry.getStatus() != WaitlistStatus.WAITING) {
            entry.setPosition(waitlist.lastPosition(shiftId) + 1);
            entry.setStatus(WaitlistStatus.WAITING);
            waitlist.save(entry);
        }
        return waiting(shiftId);
    }

    /** They no longer want the seat. */
    public List<WaitlistEntryDtoEx> leave(Long clinicId, Long shiftId, Long entryId) {
        tenant.requireMember(clinicId, DESK);
        WaitlistEntry entry = waitlist
            .findOneByIdAndShiftInstance_IdAndClinic_Id(entryId, shiftId, clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Not on this waitlist"));
        if (entry.getStatus() == WaitlistStatus.WAITING) {
            entry.setStatus(WaitlistStatus.DECLINED);
        }
        return waiting(shiftId);
    }

    /** @return whether this patient was waiting for the shift they are now booked in */
    boolean onBooked(Long shiftId, Long profileId) {
        return waitlist
            .findFirstByShiftInstance_IdAndProfile_Id(shiftId, profileId)
            .filter(e -> e.getStatus() == WaitlistStatus.WAITING)
            .map(e -> {
                e.setStatus(WaitlistStatus.ACCEPTED);
                waitlist.save(e);
                return true;
            })
            .orElse(false);
    }

    private List<WaitlistEntryDtoEx> waiting(Long shiftId) {
        return waitlist
            .findByShiftInstance_IdAndStatusOrderByPositionAsc(shiftId, WaitlistStatus.WAITING)
            .stream()
            .map(e -> {
                PatientProfile p = e.getProfile();
                return new WaitlistEntryDtoEx(e.getId(), p.getId(), p.getFullName(), p.getAccount().getPhone());
            })
            .toList();
    }

    private ShiftInstance shift(Long clinicId, Long shiftId) {
        return shifts
            .findOneByIdAndClinic_Id(shiftId, clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shift instance not found"));
    }

    private static BadRequestAlertException refused(String message, String key) {
        return new BadRequestAlertException(message, "waitlist", key);
    }
}
