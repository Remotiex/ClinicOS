package com.remotiex.clinicos.service.ex.mapper;

import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.PatientAccount;
import com.remotiex.clinicos.domain.PatientProfile;
import com.remotiex.clinicos.domain.ServiceItem;
import com.remotiex.clinicos.domain.ShiftInstance;
import com.remotiex.clinicos.domain.ShiftTemplate;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.service.ex.dto.BookingDtoEx;
import com.remotiex.clinicos.service.ex.dto.PatientDtoEx;
import com.remotiex.clinicos.service.ex.dto.PatientDtoEx.ProfileDtoEx;
import com.remotiex.clinicos.service.ex.dto.ShiftInstanceDtoEx;
import java.util.List;

/**
 * Entity → DTO mapping for the operational (booking/queue) layer. Pure functions; call inside a
 * transaction so lazy associations resolve.
 */
public final class OpsMapperEx {

    private OpsMapperEx() {}

    public static ProfileDtoEx from(PatientProfile p) {
        return new ProfileDtoEx(p.getId(), p.getFullName(), p.getBirthYear(), p.getGender(), p.getClientId());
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

    public static ShiftInstanceDtoEx from(ShiftInstance si) {
        ClinicMember doc = si.getDoctorMember();
        UserProfile prof = doc != null ? doc.getUserProfile() : null;
        ShiftTemplate tpl = si.getTemplate();
        int next = si.getNextQueueNumber() != null ? si.getNextQueueNumber() : 1;
        int capacity = si.getCapacity() != null ? si.getCapacity() : 0;
        int issued = next - 1;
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
            next,
            issued,
            capacity - issued
        );
    }

    public static BookingDtoEx from(Booking b) {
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
            b.getClientId()
        );
    }
}
