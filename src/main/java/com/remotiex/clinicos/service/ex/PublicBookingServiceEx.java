package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicPolicy;
import com.remotiex.clinicos.domain.ShiftInstance;
import com.remotiex.clinicos.domain.enumeration.BookingMode;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import com.remotiex.clinicos.repository.ex.BookingRepositoryEx;
import com.remotiex.clinicos.repository.ex.ClinicPolicyRepositoryEx;
import com.remotiex.clinicos.service.ex.dto.PublicBookingDtoEx;
import com.remotiex.clinicos.service.ex.dto.PublicBookingDtoEx.PolicyDtoEx;
import com.remotiex.clinicos.service.ex.util.SlotUtilEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** FR-28: the patient reads their booking and accepts the clinic's policy. The token in the link is the credential. */
@Service
@Transactional
public class PublicBookingServiceEx {

    private final BookingRepositoryEx bookings;
    private final ClinicPolicyRepositoryEx policies;
    private final BillingServiceEx billing;

    public PublicBookingServiceEx(BookingRepositoryEx bookings, ClinicPolicyRepositoryEx policies, BillingServiceEx billing) {
        this.bookings = bookings;
        this.policies = policies;
        this.billing = billing;
    }

    @Transactional(readOnly = true)
    public PublicBookingDtoEx view(String token) {
        return toDto(load(token));
    }

    /** Doing it twice changes nothing. */
    public PublicBookingDtoEx acceptPolicy(String token, int version) {
        Booking booking = load(token);
        ClinicPolicy policy = policies
            .findOneByClinic_IdAndActiveIsTrue(booking.getClinic().getId())
            .orElseThrow(() -> new BadRequestAlertException("This clinic has no policy", "booking", "nopolicy"));
        if (policy.getVersion() != version) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The policy has changed since the page was opened");
        }
        if (booking.getState() != BookingState.CONFIRMED) {
            throw new BadRequestAlertException("This booking is no longer open", "booking", "bookingclosed");
        }
        if (booking.getPolicyVersion() == null || !booking.getPolicyVersion().getId().equals(policy.getId())) {
            booking.setPolicyVersion(policy);
            booking.setPolicyAcceptedAt(Instant.now());
            bookings.save(booking);
        }
        return toDto(booking);
    }

    private PublicBookingDtoEx toDto(Booking b) {
        Clinic clinic = b.getClinic();
        ShiftInstance shift = b.getShiftInstance();
        boolean slots = BookingServiceEx.bookingModeOf(shift) == BookingMode.SLOTS;
        String time =
            slots && b.getQueueNumber() != null
                ? SlotUtilEx.slotAt(shift.getStartTime(), shift.getEndTime(), shift.getCapacity(), b.getQueueNumber()).startTime()
                : shift.getStartTime();
        BigDecimal due = billing.totalDue(b.getId());
        return new PublicBookingDtoEx(
            clinic.getName(),
            clinic.getAddress(),
            clinic.getPhone(),
            shift.getDoctorMember() != null ? shift.getDoctorMember().getUserProfile().getFullName() : null,
            shift.getDate(),
            time,
            slots ? null : b.getQueueNumber(),
            b.getVisitTypeService() != null ? b.getVisitTypeService().getNameAr() : null,
            b.getVisitTypeService() == null && due.signum() == 0 ? null : due,
            b.getState(),
            policy(b)
        );
    }

    /** Accepted already: the version they accepted, even if the clinic has a newer one. Otherwise the current one. */
    private PolicyDtoEx policy(Booking b) {
        ClinicPolicy accepted = b.getPolicyVersion();
        if (accepted != null) {
            return new PolicyDtoEx(accepted.getVersion(), accepted.getContentJson(), b.getPolicyAcceptedAt());
        }
        return policies
            .findOneByClinic_IdAndActiveIsTrue(b.getClinic().getId())
            .map(p -> new PolicyDtoEx(p.getVersion(), p.getContentJson(), null))
            .orElse(null);
    }

    private Booking load(String token) {
        return bookings
            .findOneByPublicToken(token)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
    }
}
