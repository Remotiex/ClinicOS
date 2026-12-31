package com.remotiex.clinicos.service.ex;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.remotiex.clinicos.domain.*;
import com.remotiex.clinicos.domain.enumeration.*;
import com.remotiex.clinicos.repository.ex.AdminConsoleRepositoryEx;
import com.remotiex.clinicos.service.ex.dto.*;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/** An owner who treats patients: a doctor for shifts, prices and the plan, but nobody to share money with. */
class OwnerDoctorExIT extends AbstractVisitExIT {

    @MockitoBean
    private SlackSenderEx slack;

    @Autowired
    private StaffServiceEx staff;

    @Autowired
    private ShiftTemplateServiceEx templates;

    @Autowired
    private ServiceCatalogServiceEx services;

    @Autowired
    private CompensationServiceEx compensation;

    @Autowired
    private SettlementServiceEx settlements;

    @Autowired
    private SubstitutionServiceEx substitutions;

    @Autowired
    private DoctorOverviewServiceEx overview;

    @Autowired
    private MeServiceEx me;

    @Autowired
    private ClinicOnboardingServiceEx onboarding;

    @Autowired
    private ClinicCopyServiceEx copies;

    @Autowired
    private AdminConsoleRepositoryEx console;

    private ClinicMember owner;

    @BeforeEach
    void findOwner() {
        owner = em
            .createQuery("select m from ClinicMember m where m.clinic.id = :id and m.role = :role", ClinicMember.class)
            .setParameter("id", clinicId)
            .setParameter("role", MemberRole.OWNER)
            .getSingleResult();
    }

    @Test
    void anOwnerGetsShiftsAndPricesOnlyWhileTreatingPatients() {
        assertRefused("invaliddoctor", () -> templates.create(clinicId, shiftVm(owner.getId())));
        assertRefused("invaliddoctor", () -> services.create(clinicId, serviceVm(owner.getId())));
        assertThat(staff.listStaff(clinicId)).extracting(StaffDtoEx::role).containsExactly(MemberRole.DOCTOR);
        assertThat(membership().doctor()).isFalse();

        staff.setTreatsPatients(clinicId, true);
        Long template = templates.create(clinicId, shiftVm(owner.getId())).id();
        services.create(clinicId, serviceVm(owner.getId()));
        assertThat(staff.listStaff(clinicId)).extracting(StaffDtoEx::role).containsExactly(MemberRole.OWNER, MemberRole.DOCTOR);
        assertThat(membership().doctor()).isTrue();

        assertRefused("ownerhasshifts", () -> staff.setTreatsPatients(clinicId, false));
        ShiftTemplateVM off = shiftVm(owner.getId());
        off.setActive(false);
        templates.update(clinicId, template, off);
        assertThat(staff.setTreatsPatients(clinicId, false).doctor()).isFalse();
    }

    @Test
    void onlyTheOwnerDecidesIt() {
        signIn(doctor);
        assertForbidden(() -> staff.setTreatsPatients(clinicId, true));
        signIn(receptionist());
        assertForbidden(() -> staff.setTreatsPatients(clinicId, true));
    }

    /** No pay agreement, and the clinic keeps it all, also for what is added or left unpaid. */
    @Test
    void whatTheOwnerBringsInIsTheClinics() {
        shift.setDoctorMember(owner);
        em.flush();
        pay("200");
        assertLedger("200", "0", "0", "200");
        addProcedure();
        done();
        assertLedger("200", "200", "0", "400");
        pay("200");
        assertLedger("400", "0", "0", "400");
        assertThat(balance(LedgerAccountType.DOCTOR_PAYABLE)).isZero();
    }

    @Test
    void correctingAnOwnersPaymentKeepsItTheClinics() {
        shift.setDoctorMember(owner);
        em.flush();
        Long payment = pay("300");
        correct(payment, "250");
        assertLedger("250", "0", "0", "250");
    }

    @Test
    void theOwnerHasNoPayAgreementAndNoSettlement() {
        staff.setTreatsPatients(clinicId, true);
        CompensationVM vm = new CompensationVM();
        vm.setModel(CompModel.PERCENTAGE);
        vm.setParamsJson("{\"doctor_pct\":60}");
        vm.setEffectiveFrom(today);
        assertRefused("invaliddoctor", () -> compensation.create(clinicId, owner.getId(), vm));
        assertRefused("invaliddoctor", () -> settlements.report(clinicId, owner.getId(), today, today));
    }

    @Test
    void theOwnerCanStandInForAnotherDoctor() {
        ShiftInstance tomorrow = shiftOn(today.plusDays(1));
        em.flush();
        assertThat(substitutions.doctors(clinicId, tomorrow.getId())).isEmpty();
        assertRefused("invaliddoctor", () -> substitutions.changeDoctor(clinicId, tomorrow.getId(), owner.getId()));

        staff.setTreatsPatients(clinicId, true);
        em.flush();
        assertThat(substitutions.doctors(clinicId, tomorrow.getId()))
            .extracting(DoctorChoiceDtoEx::memberId)
            .containsExactly(owner.getId());
        substitutions.changeDoctor(clinicId, tomorrow.getId(), owner.getId());
        assertThat(tomorrow.getDoctorMember()).isEqualTo(owner);
    }

    @Test
    void theOwnersWeekIsShownWithoutEarnings() {
        staff.setTreatsPatients(clinicId, true);
        shift.setDoctorMember(owner);
        em.flush();
        assertThat(overview.overview().shifts()).isNotEmpty();
        assertThat(overview.overview().clinics()).isEmpty();
    }

    @Test
    void anOwnerWhoTreatsPatientsTakesTheSoloPlansOnlyDoctor() {
        Long id = signUp("201055500911", true);
        paysForSolo(id);
        assertThat(staff.listStaff(id)).extracting(StaffDtoEx::role).containsExactly(MemberRole.OWNER);
        assertRefused("notinpackage", () -> staff.addStaff(id, staffVm("201055500912")));

        Long other = signUp("201055500913", false);
        paysForSolo(other);
        staff.addStaff(other, staffVm("201055500914"));
        em.flush();
        assertRefused("notinpackage", () -> staff.setTreatsPatients(other, true));
    }

    @Test
    void theConsoleCountsTheOwnerAsADoctorWhoNeedsNoPay() {
        Long id = signUp("201055500915", true);
        em.flush();
        assertThat(progress(id).getDoctor()).isTrue();
        assertThat(progress(id).getPay()).isTrue();

        Long other = signUp("201055500916", false);
        em.flush();
        assertThat(progress(other).getDoctor()).isFalse();
        assertThat(progress(other).getPay()).isFalse();
        staff.addStaff(other, staffVm("201055500917"));
        em.flush();
        assertThat(progress(other).getDoctor()).isTrue();
        assertThat(progress(other).getPay()).isFalse();
    }

    @Test
    void copyingAClinicTakesTheOwnersShiftsAndPricesAlong() {
        Long source = signUp("201055500918", true);
        Long ownerId = staff.listStaff(source).getFirst().memberId();
        templates.create(source, shiftVm(ownerId));
        services.create(source, serviceVm(ownerId));
        AddClinicVM vm = new AddClinicVM();
        vm.setName("Second");
        Long target = onboarding.addClinicForCurrentUser(vm).clinicId();
        em.flush();

        CopyClinicVM copy = new CopyClinicVM();
        copy.setSections(java.util.Set.of(CopyClinicVM.Section.STAFF, CopyClinicVM.Section.SERVICES, CopyClinicVM.Section.SHIFTS));
        CopyClinicResultEx result = copies.copy(target, source, copy);
        assertThat(result.shifts().copied()).isEqualTo(1);
        assertThat(result.services().copied()).isEqualTo(1);
        assertThat(templates.list(target, null)).extracting(ShiftTemplateDtoEx::doctorMemberId).doesNotContain(ownerId);
        assertThat(staff.listStaff(target)).extracting(StaffDtoEx::role).containsExactly(MemberRole.OWNER);
    }

    private AdminConsoleRepositoryEx.ClinicProgress progress(Long id) {
        return console.progressOf(List.of(id)).getFirst();
    }

    private MeDtoEx.MembershipDtoEx membership() {
        return me.me().memberships().getFirst();
    }

    private Long signUp(String phone, boolean treats) {
        ClinicSignupVM vm = new ClinicSignupVM();
        vm.setOwnerFullName("Owner " + phone);
        vm.setOwnerPhone(phone);
        vm.setPassword("secret1");
        vm.setClinicName("Clinic " + phone);
        vm.setTreatsPatients(treats);
        ClinicSignupResultEx result = onboarding.signup(vm);
        em.flush();
        signIn(result.login());
        return result.clinicId();
    }

    private static AddStaffVM staffVm(String phone) {
        AddStaffVM vm = new AddStaffVM();
        vm.setRole(MemberRole.DOCTOR);
        vm.setFullName("Doctor " + phone);
        vm.setPhone(phone);
        vm.setPassword("secret1");
        return vm;
    }

    private static ShiftTemplateVM shiftVm(Long doctorId) {
        ShiftTemplateVM vm = new ShiftTemplateVM();
        vm.setDoctorMemberId(doctorId);
        vm.setWeekday(LocalDate.now().getDayOfWeek().getValue());
        vm.setStartTime("17:00");
        vm.setEndTime("21:00");
        vm.setCapacity(10);
        return vm;
    }

    private static ServiceItemVM serviceVm(Long doctorId) {
        ServiceItemVM vm = new ServiceItemVM();
        vm.setDoctorMemberId(doctorId);
        vm.setKind(ServiceKind.KASHF);
        vm.setNameAr("كشف");
        vm.setPrice(new BigDecimal("300"));
        return vm;
    }

    private void paysForSolo(Long id) {
        em.flush();
        em.createQuery("select s from ClinicSubscription s where s.clinic.id = :id", ClinicSubscription.class)
            .setParameter("id", id)
            .getSingleResult()
            .planVersion(packageOnSale("SOLO"))
            .status(SubscriptionStatus.ACTIVE);
        em.flush();
    }

    private static void assertRefused(String key, ThrowingCallable call) {
        assertThatThrownBy(call)
            .isInstanceOf(BadRequestAlertException.class)
            .extracting(e -> ((BadRequestAlertException) e).getErrorKey())
            .isEqualTo(key);
    }
}
