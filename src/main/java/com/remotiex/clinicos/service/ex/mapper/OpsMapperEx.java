package com.remotiex.clinicos.service.ex.mapper;

import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.PatientAccount;
import com.remotiex.clinicos.domain.PatientProfile;
import com.remotiex.clinicos.domain.ServiceItem;
import com.remotiex.clinicos.domain.ShiftInstance;
import com.remotiex.clinicos.domain.ShiftTemplate;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.domain.enumeration.BookingMode;
import com.remotiex.clinicos.service.ex.dto.BookingDtoEx;
import com.remotiex.clinicos.service.ex.dto.PatientDtoEx;
import com.remotiex.clinicos.service.ex.dto.PatientDtoEx.ProfileDtoEx;
import com.remotiex.clinicos.service.ex.dto.ShiftInstanceDtoEx;
import com.remotiex.clinicos.service.ex.util.SlotUtilEx;
import java.math.BigDecimal;
import java.util.List;

/**
 * Entity → DTO mapping for the operational (booking/queue) layer. Pure functions; call inside a
 * transaction so lazy associations resolve.
 */
public final class OpsMapperEx {

    private OpsMapperEx() {}

    public static ProfileDtoEx from(PatientProfile p) {
        return new ProfileDtoEx(p.getId(), p.getFullName(), p.getBirthYear(), p.getGender(), p.getFileNumber(), p.getClientId());
    }

    public static PatientDtoEx from(PatientAccount account, List<PatientProfile> profiles) {
        return new PatientDtoEx(
            account.getId(),
            account.getPhone(),
            account.getIsBlocked(),
            account.getBlockReason(),
            profiles.stream().map(OpsMapperEx::from).toList()
        );
    }

    /**
     * @param mode            from the shift's template (ad-hoc instances default to NUMBER).
     * @param occupiedSeats   bookings in {@code BookingStateMachineEx.seatConsumingStates()}.
     *
     * <p>{@code booked} counts <b>seats</b> in BOTH modes — it is no longer {@code nextQueueNumber - 1}
     * for NUMBER shifts. That old formula counted numbers <i>issued</i>, so it never went down when a
     * patient cancelled and it disagreed with the capacity rule the booking endpoint actually enforces.
     * Consequences the FE must expect: {@code booked} can now decrease (and {@code remaining} increase)
     * without anything being deleted, and {@code nextQueueNumber} may exceed {@code capacity} on a shift
     * that still has room. Only {@code remaining} answers "can I book?".
     */
    public static ShiftInstanceDtoEx from(ShiftInstance si, BookingMode mode, long occupiedSeats, long waiting) {
        ClinicMember doc = si.getDoctorMember();
        UserProfile prof = doc != null ? doc.getUserProfile() : null;
        ShiftTemplate tpl = si.getTemplate();
        int next = si.getNextQueueNumber() != null ? si.getNextQueueNumber() : 1;
        int capacity = si.getCapacity() != null ? si.getCapacity() : 0;

        int booked = (int) occupiedSeats;
        Integer slotMinutes = null;
        if (mode == BookingMode.SLOTS) {
            try {
                slotMinutes = SlotUtilEx.slotMinutes(si.getStartTime(), si.getEndTime(), si.getCapacity());
            } catch (RuntimeException notSlottable) {
                slotMinutes = null; // misconfigured shift; the slots endpoint reports why
            }
        }

        return new ShiftInstanceDtoEx(
            si.getId(),
            tpl != null ? tpl.getId() : null,
            doc != null ? doc.getId() : null,
            prof != null ? prof.getFullName() : null,
            si.getDate(),
            si.getStartTime(),
            si.getEndTime(),
            si.getCapacity(),
            si.getStatus(),
            mode,
            next,
            booked,
            capacity - booked,
            slotMinutes,
            si.getReplacedDoctor() != null ? si.getReplacedDoctor().getUserProfile().getFullName() : null,
            waiting
        );
    }

    /** Without the patient's link, which shows prices that some doctors don't get to see. */
    public static BookingDtoEx from(Booking b) {
        return from(b, null, null, null);
    }

    public static BookingDtoEx forDesk(Booking b, BigDecimal totalDue, BigDecimal totalPaid) {
        return from(b, totalDue, totalPaid, b.getPublicToken());
    }

    /** A queue row: the visit with what it owes and what it has paid. */
    public static BookingDtoEx from(Booking b, BigDecimal totalDue, BigDecimal totalPaid, String publicToken) {
        PatientProfile profile = b.getProfile();
        PatientAccount account = b.getAccount();
        ServiceItem visit = b.getVisitTypeService();
        return new BookingDtoEx(
            b.getId(),
            b.getShiftInstance() != null ? b.getShiftInstance().getId() : null,
            b.getState(),
            b.getQueueNumber(),
            b.getQueuePosition(),
            b.getIsSkipped(),
            b.getIsOverbook(),
            b.getSource(),
            b.getCancellationReason(),
            profile != null ? profile.getId() : null,
            profile != null ? profile.getFullName() : null,
            account != null ? account.getPhone() : null,
            visit != null ? visit.getId() : null,
            visit != null ? visit.getNameAr() : null,
            b.getParentBooking() != null ? b.getParentBooking().getId() : null,
            b.getClientId(),
            totalDue,
            totalPaid,
            publicToken,
            b.getPolicyAcceptedAt()
        );
    }
}
