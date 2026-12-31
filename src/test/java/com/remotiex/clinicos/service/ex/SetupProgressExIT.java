package com.remotiex.clinicos.service.ex;

import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.ClinicPolicy;
import com.remotiex.clinicos.domain.CompensationAgreement;
import com.remotiex.clinicos.domain.ShiftTemplate;
import com.remotiex.clinicos.domain.enumeration.BookingMode;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.MemberStatus;
import com.remotiex.clinicos.service.ex.dto.SetupProgressDtoEx;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** How far the setup is. The fixture's clinic has a doctor with a pay agreement and a price, but no working days. */
class SetupProgressExIT extends AbstractVisitExIT {

    @Autowired
    private SetupProgressServiceEx setup;

    @Autowired
    private MeServiceEx me;

    @Test
    void aClinicIsReadyWhenAPatientCanBeBookedAndPay() {
        SetupProgressDtoEx before = setup.get(clinicId);
        assertThat(before.doctors()).isTrue();
        assertThat(before.otherDoctors()).isTrue();
        assertThat(before.prices()).isTrue();
        assertThat(before.pay()).isTrue();
        assertThat(before.workingDays()).isFalse();
        assertThat(before.ready()).isFalse();
        assertThat(setupDone()).isFalse();

        workingDay(doctor);
        assertThat(setup.get(clinicId).ready()).isTrue();
        assertThat(setupDone()).isTrue();
    }

    @Test
    void aDoctorWithoutAPayAgreementIsNotReady() {
        workingDay(doctor);
        em.createQuery("select a from CompensationAgreement a where a.doctorMember = :doctor", CompensationAgreement.class)
            .setParameter("doctor", doctor)
            .getResultList()
            .forEach(a -> a.setEffectiveTo(today));
        em.flush();
        assertThat(setup.get(clinicId).pay()).isFalse();
        assertThat(setup.get(clinicId).ready()).isFalse();
    }

    /** Nobody to share with, so no pay step. */
    @Test
    void anOwnerWhoWorksAloneNeedsNoPayAgreement() {
        doctor.setStatus(MemberStatus.DEACTIVATED);
        em.flush();
        assertThat(setup.get(clinicId).doctors()).isFalse();
        assertThat(setup.get(clinicId).ready()).isFalse();

        ClinicMember owner = owner();
        owner.setTreatsPatients(true);
        workingDay(owner);
        SetupProgressDtoEx alone = setup.get(clinicId);
        assertThat(alone.ownerTreats()).isTrue();
        assertThat(alone.otherDoctors()).isFalse();
        assertThat(alone.pay()).isTrue();
        assertThat(alone.ready()).isTrue();
    }

    @Test
    void theRestIsListedButNotNeeded() {
        clinic.setAddress(null);
        clinic.setPhone(null);
        em.flush();
        SetupProgressDtoEx before = setup.get(clinicId);
        assertThat(before.contact()).isFalse();
        assertThat(before.policy()).isFalse();

        clinic.setAddress("12 Nile St");
        em.flush();
        assertThat(setup.get(clinicId).contact()).isFalse();
        clinic.setPhone("01000000000");
        save(new ClinicPolicy().clinic(clinic).version(1).contentJson("{}").active(true));
        em.flush();
        assertThat(setup.get(clinicId).contact()).isTrue();
        assertThat(setup.get(clinicId).policy()).isTrue();
    }

    @Test
    void onlyTheOwnerSeesIt() {
        signIn(doctor);
        assertForbidden(() -> setup.get(clinicId));
    }

    private boolean setupDone() {
        return me
            .me()
            .memberships()
            .stream()
            .filter(m -> m.clinicId().equals(clinicId))
            .findFirst()
            .orElseThrow()
            .setupDone();
    }

    private ClinicMember owner() {
        return em
            .createQuery("select m from ClinicMember m where m.clinic.id = :id and m.role = :role", ClinicMember.class)
            .setParameter("id", clinicId)
            .setParameter("role", MemberRole.OWNER)
            .getSingleResult();
    }

    private void workingDay(ClinicMember member) {
        save(
            new ShiftTemplate()
                .clinic(clinic)
                .doctorMember(member)
                .weekday(0)
                .startTime("09:00")
                .endTime("12:00")
                .capacity(5)
                .bookingMode(BookingMode.NUMBER)
                .active(true)
        );
        em.flush();
    }
}
