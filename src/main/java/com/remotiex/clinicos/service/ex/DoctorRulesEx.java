package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.enumeration.MemberRole;

/**
 * Who is a doctor of a clinic: a DOCTOR, or an OWNER who treats patients. {@code ClinicMemberRepositoryEx} has the same
 * rule as a query.
 */
public final class DoctorRulesEx {

    private DoctorRulesEx() {}

    public static boolean isDoctor(ClinicMember member) {
        return member.getRole() == MemberRole.DOCTOR || (member.getRole() == MemberRole.OWNER && treats(member));
    }

    /**
     * Whether the clinic pays this doctor, so that they need a pay agreement. What an owner brings in is the clinic's own,
     * also after they stop treating patients.
     */
    public static boolean isPaid(ClinicMember doctor) {
        return doctor.getRole() != MemberRole.OWNER;
    }

    private static boolean treats(ClinicMember owner) {
        return Boolean.TRUE.equals(owner.getTreatsPatients());
    }
}
