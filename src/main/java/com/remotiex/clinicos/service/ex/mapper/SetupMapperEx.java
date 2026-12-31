package com.remotiex.clinicos.service.ex.mapper;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.ClinicPolicy;
import com.remotiex.clinicos.domain.CompensationAgreement;
import com.remotiex.clinicos.domain.ServiceItem;
import com.remotiex.clinicos.domain.ShiftTemplate;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.service.ex.DoctorRulesEx;
import com.remotiex.clinicos.service.ex.dto.ClinicPolicyDtoEx;
import com.remotiex.clinicos.service.ex.dto.ClinicSettingsDtoEx;
import com.remotiex.clinicos.service.ex.dto.CompensationDtoEx;
import com.remotiex.clinicos.service.ex.dto.ServiceItemDtoEx;
import com.remotiex.clinicos.service.ex.dto.ShiftTemplateDtoEx;
import com.remotiex.clinicos.service.ex.dto.StaffDtoEx;

/**
 * Shared entity → setup-DTO mapping, used by both the owner-facing setup services and the
 * super-admin read-only overview. Pure functions; call inside a transaction so lazy associations
 * (e.g. member → userProfile) resolve.
 */
public final class SetupMapperEx {

    private SetupMapperEx() {}

    public static ClinicSettingsDtoEx from(Clinic c) {
        return new ClinicSettingsDtoEx(
            c.getId(),
            c.getName(),
            c.getSlug(),
            c.getSpecialty(),
            c.getAddress(),
            c.getPhone(),
            c.getWhatsappNumber(),
            c.getConfirmationMode(),
            c.getQueuePolicy(),
            c.getFirstVisitFeeScope(),
            c.getPendingTtlMinutes(),
            c.getNoShowAutoHours()
        );
    }

    public static ClinicPolicyDtoEx from(ClinicPolicy p) {
        return new ClinicPolicyDtoEx(p.getId(), p.getVersion(), p.getContentJson(), p.getActive());
    }

    public static StaffDtoEx from(ClinicMember m) {
        UserProfile p = m.getUserProfile();
        return new StaffDtoEx(
            m.getId(),
            m.getRole(),
            m.getStatus(),
            p != null ? p.getId() : null,
            p != null ? p.getFullName() : null,
            p != null ? p.getPhone() : null,
            DoctorRulesEx.isDoctor(m)
        );
    }

    public static ServiceItemDtoEx from(ServiceItem s) {
        ClinicMember doc = s.getDoctorMember();
        UserProfile prof = doc != null ? doc.getUserProfile() : null;
        return new ServiceItemDtoEx(
            s.getId(),
            s.getKind(),
            s.getNameAr(),
            s.getPrice(),
            s.getFollowupWindowDays(),
            s.getFollowupPrice(),
            s.getActive(),
            doc != null ? doc.getId() : null,
            prof != null ? prof.getFullName() : null
        );
    }

    public static CompensationDtoEx from(CompensationAgreement a) {
        return new CompensationDtoEx(
            a.getId(),
            a.getDoctorMember() != null ? a.getDoctorMember().getId() : null,
            a.getModel(),
            a.getParamsJson(),
            a.getCollectionBy(),
            a.getEffectiveFrom(),
            a.getEffectiveTo()
        );
    }

    public static ShiftTemplateDtoEx from(ShiftTemplate t) {
        ClinicMember doc = t.getDoctorMember();
        UserProfile prof = doc != null ? doc.getUserProfile() : null;
        return new ShiftTemplateDtoEx(
            t.getId(),
            doc != null ? doc.getId() : null,
            prof != null ? prof.getFullName() : null,
            t.getWeekday(),
            t.getStartTime(),
            t.getEndTime(),
            t.getCapacity(),
            t.getBookingMode(),
            t.getActive()
        );
    }
}
