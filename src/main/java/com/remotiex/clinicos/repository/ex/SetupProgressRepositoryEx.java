package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.Clinic;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * How far a clinic's setup is, worked out from what exists. The app and the ClinicOS team's console share these
 * conditions, each about a clinic {@code c}.
 */
@Repository
public interface SetupProgressRepositoryEx extends JpaRepository<Clinic, Long> {
    String ENUMS = "com.remotiex.clinicos.domain.enumeration.";
    String ACTIVE = "m.clinic = c and m.status = " + ENUMS + "MemberStatus.ACTIVE and ";

    // No brackets around these conditions, not even after "not": the query parser needs up to 390 MB for a pair, and the
    // server then runs out of memory while it starts. QueryCostExTest checks every query.

    // The setup steps. A payment is refused for a doctor without a pay agreement, so every active doctor needs one, except the owner.
    String HAS_DOCTOR = "exists (select 1 from ClinicMember m where " + ACTIVE + ClinicMemberRepositoryEx.IS_DOCTOR + ")";
    String HAS_SERVICE = "exists (select 1 from ServiceItem s where s.clinic = c and s.active = true)";
    String HAS_SHIFT =
        "exists (select 1 from ShiftTemplate t where t.clinic = c and t.active = true and t.doctorMember.status = " +
        ENUMS +
        "MemberStatus.ACTIVE)";
    String HAS_DOCTOR_WITHOUT_PAY =
        "exists (select 1 from ClinicMember m left join CompensationAgreement a on a.doctorMember = m and a.effectiveTo is null where " +
        ACTIVE +
        "m.role = " +
        ENUMS +
        "MemberRole.DOCTOR and a.id is null)";
    String HAS_PAY = HAS_DOCTOR + " and not " + HAS_DOCTOR_WITHOUT_PAY;

    /** A patient can be booked, and their payment recorded. Everything else can wait. */
    String READY = HAS_SERVICE + " and " + HAS_SHIFT + " and " + HAS_PAY;

    @Query("select c.id from Clinic c where c.id in :ids and " + READY)
    List<Long> readyOf(@Param("ids") Collection<Long> ids);

    @Query(
        "select " +
            "case when exists (select 1 from ClinicMember m where " +
            ACTIVE +
            "m.role = " +
            ENUMS +
            "MemberRole.DOCTOR) then true else false end as otherDoctors, " +
            "case when " +
            HAS_DOCTOR +
            " then true else false end as doctors, " +
            "case when " +
            HAS_SERVICE +
            " then true else false end as prices, " +
            "case when " +
            HAS_PAY +
            " then true else false end as pay, " +
            "case when " +
            HAS_SHIFT +
            " then true else false end as workingDays, " +
            "case when " +
            READY +
            " then true else false end as ready, " +
            "case when exists (select 1 from ClinicMember m where " +
            ACTIVE +
            "m.role = " +
            ENUMS +
            "MemberRole.RECEPTIONIST) then true else false end as receptionist, " +
            "case when c.address <> '' and c.phone <> '' then true else false end as contact, " +
            "case when exists (select 1 from ClinicPolicy p where p.clinic = c and p.active = true) then true else false end as policy, " +
            "case when exists (select 1 from Booking b where b.clinic = c) then true else false end as booked, " +
            "case when exists (select 1 from Receipt r where r.clinic = c) then true else false end as paid " +
            "from Clinic c where c.id = :clinicId"
    )
    SetupProgress progressOf(@Param("clinicId") Long clinicId);

    interface SetupProgress {
        boolean getOtherDoctors();
        boolean getDoctors();
        boolean getPrices();
        boolean getPay();
        boolean getWorkingDays();
        boolean getReady();
        boolean getReceptionist();
        boolean getContact();
        boolean getPolicy();
        boolean getBooked();
        boolean getPaid();
    }
}
