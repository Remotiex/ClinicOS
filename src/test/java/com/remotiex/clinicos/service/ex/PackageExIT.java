package com.remotiex.clinicos.service.ex;

import static com.remotiex.clinicos.domain.enumeration.SubscriptionStatus.ACTIVE;
import static com.remotiex.clinicos.domain.enumeration.SubscriptionStatus.PAST_DUE;
import static com.remotiex.clinicos.domain.enumeration.SubscriptionStatus.READ_ONLY;
import static com.remotiex.clinicos.domain.enumeration.SubscriptionStatus.TRIALING;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.matches;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;

import com.remotiex.clinicos.domain.*;
import com.remotiex.clinicos.domain.enumeration.*;
import com.remotiex.clinicos.service.ex.dto.*;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.web.server.ResponseStatusException;

/** Choosing a package, its versions, moving clinics between them, exceptions and switches. The clock is moved by hand. */
class PackageExIT extends AbstractVisitExIT {

    private static final LocalDate SIGNUP = LocalDate.of(2027, 1, 17);
    private static final LocalDate TRIAL_END = LocalDate.of(2027, 1, 31);

    @MockitoBean
    private SlackSenderEx slack;

    @MockitoSpyBean
    private ClinicClockEx clock;

    @Autowired
    private ClinicOnboardingServiceEx onboarding;

    @Autowired
    private SubscriptionJobEx job;

    @Autowired
    private AdminSubscriptionServiceEx team;

    @Autowired
    private OwnerSubscriptionServiceEx owner;

    @Autowired
    private StaffServiceEx staff;

    @Autowired
    private PackageServiceEx packages;

    @Autowired
    private FeatureServiceEx features;

    @Autowired
    private EntitlementServiceEx entitlements;

    @Autowired
    private MeServiceEx me;

    @Autowired
    private AdminMonitoringServiceEx monitoring;

    private Long id;

    @BeforeEach
    void trial() {
        on(SIGNUP);
        id = newClinic();
    }

    // --- Choosing ---

    @Test
    void withoutAChoiceThereIsNoInvoiceAndTheSameGrace() {
        assertThat(now().status()).isEqualTo(TRIALING);
        assertThat(now().plan()).isNull();
        assertThat(now().price()).isNull();
        assertThat(now().suggested()).isEqualTo(packageOnSale("SOLO").getId());
        assertRefused("nopackage", () -> team.issueNextInvoice(id, "x"));
        runJobOn(TRIAL_END.minusDays(7));
        assertThat(now().invoices()).isEmpty();

        clearInvocations(slack);
        runJobOn(TRIAL_END);
        assertThat(now().status()).isEqualTo(PAST_DUE);
        verify(slack).send(matches("(?s).*no package chosen.*Fits: Solo.*Read-only from: 2027-02-07.*"));
        runJobOn(TRIAL_END.plusDays(6));
        assertThat(now().status()).isEqualTo(PAST_DUE);
        runJobOn(TRIAL_END.plusDays(7));
        assertThat(now().status()).isEqualTo(READ_ONLY);
        assertThat(now().invoices()).isEmpty();

        on(LocalDate.of(2027, 3, 10));
        choose("SOLO");
        assertThat(now().invoices().getFirst().firstDay()).isEqualTo("2027-03-10");
        pay();
        assertThat(now().status()).isEqualTo(ACTIVE);
        assertThat(now().coveredUntil()).isEqualTo("2027-04-10");
    }

    @Test
    void choosingInTheLastWeekIssuesTheInvoiceAtOnce() {
        runJobOn(TRIAL_END.minusDays(3));
        choose("CLINIC");
        assertThat(now().invoices()).hasSize(1);
        assertThat(now().invoices().getFirst().netAmount()).isEqualByComparingTo("999");
    }

    @Test
    void addingADoctorWhileTryingOutgrowsSoloInsteadOfBeingRefused() {
        choose("SOLO");
        runJobOn(TRIAL_END.minusDays(5));
        assertThat(now().invoices()).hasSize(1);
        add(MemberRole.DOCTOR, 1);
        assertThat(now().plan().code()).isEqualTo("SOLO");
        add(MemberRole.DOCTOR, 2);
        assertThat(now().plan()).isNull();
        assertThat(now().invoices().getFirst().status()).isEqualTo(SubscriptionInvoiceStatus.VOIDED);
        assertThat(now().suggested()).isEqualTo(packageOnSale("CLINIC").getId());
        assertThat(now().fitting()).containsExactly(packageOnSale("CLINIC").getId());
        assertRefused("stafftoomany", () -> choose("SOLO"));
        assertThat(team.get(id).history().getFirst().type()).isEqualTo(SubscriptionEventType.PLAN_OUTGROWN);
    }

    @Test
    void theClickedPackageIsRemembered() {
        ClinicSignupVM vm = new ClinicSignupVM();
        vm.setOwnerFullName("New owner");
        vm.setOwnerPhone("01055500977");
        vm.setPassword("a-password-1");
        vm.setClinicName("From the landing page");
        vm.setPlan("CLINIC");
        id = onboarding.signup(vm).clinicId();
        em.flush();
        AdminSubscriptionDtoEx seen = team.get(id);
        assertThat(seen.subscription().plan()).isNull();
        assertThat(seen.subscription().wanted()).isEqualTo(packageOnSale("CLINIC").getId());
        team.changePlan(id, new SupportPlanVM(packageOnSale("SOLO").getId(), null, "x"));
        assertThat(team.get(id).subscription().wanted()).isNull();
    }

    @Test
    void aPackageThatIsNotSoldCannotBeChosen() {
        Long solo = solo().id();
        Long version = packageOnSale("SOLO").getId();
        packages.setOnSale(solo, new PackageSaleVM(false, "x"));
        assertThat(now().plans()).extracting(SubscriptionPlanDtoEx::code).containsExactly("CLINIC");
        assertThatThrownBy(() -> owner.choosePlan(id, version)).isInstanceOf(ResponseStatusException.class);
        assertRefused("lastpackage", () -> packages.setOnSale(byCode("CLINIC").id(), new PackageSaleVM(false, "x")));
    }

    // --- Versions ---

    @Test
    void aPublishedVersionNeverChangesAndExistingClinicsKeepIt() {
        choose("SOLO");
        PackageDtoEx.Version first = solo().versions().getFirst();
        publishSolo("599", 1, null);
        assertThat(solo().versions()).hasSize(2);
        assertThat(solo().versions().getLast())
            .extracting(PackageDtoEx.Version::price, PackageDtoEx.Version::values, PackageDtoEx.Version::nameEn)
            .containsExactly(first.price(), first.values(), first.nameEn());
        assertThat(solo().versions())
            .extracting(PackageDtoEx.Version::status)
            .containsExactly(PackageDtoEx.Status.CURRENT, PackageDtoEx.Status.OLD);

        runJobOn(TRIAL_END);
        assertThat(now().price()).isEqualByComparingTo("499");
        assertThat(now().invoices().getFirst().netAmount()).isEqualByComparingTo("499");
        assertThat(now().plans().getFirst().price()).isEqualByComparingTo("599");
    }

    @Test
    void twoPeopleCannotOverwriteEachOthersDraft() {
        packages.saveDraft(solo().id(), draft(null, "550", 1));
        assertRefused("draftchanged", () -> packages.saveDraft(solo().id(), draft(null, "560", 1)));
        packages.saveDraft(solo().id(), draft(1, "570", 1));
        assertRefused("draftchanged", () -> packages.publish(solo().id(), new PublishPackageVM(1, null)));
        assertRefused("draftchanged", () -> packages.deleteDraft(solo().id(), 1));
        packages.deleteDraft(solo().id(), 2);
        assertThat(solo().versions()).hasSize(1);
        assertThat(now().plans().getFirst().price()).isEqualByComparingTo("499");
    }

    @Test
    void aVersionCanWaitForItsDayAndBeWithdrawn() {
        assertRefused("invalidday", () -> publishSolo("599", 1, SIGNUP.minusDays(1)));
        Integer revision = solo().versions().getFirst().revision();
        packages.publish(solo().id(), new PublishPackageVM(revision, SIGNUP.plusDays(5)));
        assertThat(now().plans().getFirst().price()).isEqualByComparingTo("499");
        assertRefused("versionscheduled", () -> packages.saveDraft(solo().id(), draft(null, "600", 1)));
        packages.withdraw(solo().id());
        assertThat(solo().versions().getFirst().status()).isEqualTo(PackageDtoEx.Status.DRAFT);
        packages.publish(solo().id(), new PublishPackageVM(solo().versions().getFirst().revision(), SIGNUP.plusDays(5)));
        on(SIGNUP.plusDays(5));
        assertThat(now().plans().getFirst().price()).isEqualByComparingTo("599");
        assertRefused("notscheduled", () -> packages.withdraw(solo().id()));
    }

    @Test
    void aNewPackageIsHiddenUntilPublished() {
        PackageDtoEx centre = packages.create(new NewPackageVM("CENTRE", draft(null, "2499", null)));
        assertThat(now().plans()).hasSize(2);
        packages.publish(centre.id(), new PublishPackageVM(1, null));
        assertThat(now().plans()).extracting(SubscriptionPlanDtoEx::code).containsExactly("SOLO", "CLINIC", "CENTRE");
        assertRefused("codeexists", () -> packages.create(new NewPackageVM("CENTRE", draft(null, "1", null))));
        List<PackageDraftVM.Value> tooFew = draft(null, "1", 1).values().subList(1, 3);
        assertRefused("invalidvalues", () ->
            packages.saveDraft(centre.id(), new PackageDraftVM(null, "س", "x", BillingInterval.MONTHLY, BigDecimal.TEN, tooFew))
        );
    }

    // --- Moving ---

    @Test
    void aDearerVersionStartsWithTheFirstRenewalAfterThirtyDays() {
        activeOnSolo();
        publishSolo("599", 1, null);
        PackageMoveDtoEx offered = moves().getFirst();
        assertThat(offered.price()).isEqualByComparingTo("499");
        assertThat(offered.from()).as("28 February is too soon").isEqualTo("2027-03-31");
        assertThat(offered.waiting()).isNull();

        move();
        assertThat(moves().getFirst().waiting()).isEqualTo(PackageMoveDtoEx.Waiting.MOVE);
        assertThat(now().price()).as("nothing changes before the renewal").isEqualByComparingTo("499");
        assertThat(now().nextPlanFrom()).isEqualTo("2027-03-31");
        assertRefused("changewaiting", this::move);

        runJobOn(LocalDate.of(2027, 2, 21));
        assertThat(now().invoices().getFirst().netAmount()).isEqualByComparingTo("499");
        pay();
        assertThat(now().price()).isEqualByComparingTo("499");
        runJobOn(LocalDate.of(2027, 3, 24));
        assertThat(now().invoices().getFirst().netAmount()).isEqualByComparingTo("599");
        assertRefused("moveinvoiced", () -> packages.cancelMove(solo().id(), id));
        pay();
        runJobOn(LocalDate.of(2027, 3, 31));
        assertThat(now().price()).isEqualByComparingTo("599");
        assertThat(moves()).isEmpty();
    }

    @Test
    void aMoveCanBeCancelledBeforeItsInvoice() {
        activeOnSolo();
        publishSolo("599", 1, null);
        move();
        packages.cancelMove(solo().id(), id);
        assertThat(now().nextPlan()).isNull();
        assertThat(moves().getFirst().waiting()).isNull();
        assertRefused("nomove", () -> packages.cancelMove(solo().id(), id));
        em.flush();
        assertThat(monitoring.audit(id, org.springframework.data.domain.PageRequest.of(0, 5)))
            .extracting(AdminAuditEntryEx::action)
            .startsWith("CANCEL_MOVE", "MOVE");
    }

    @Test
    void aVersionThatOnlyGivesMoreAppliesAtOnceAndACheaperOneNextPeriod() {
        activeOnSolo();
        publishSolo("499", 2, null);
        assertThat(moves().getFirst().atOnce()).isTrue();
        move();
        assertThat(moves()).isEmpty();
        assertThat(now().plan().maxDoctors()).isEqualTo(2);

        add(MemberRole.DOCTOR, 1);
        add(MemberRole.DOCTOR, 2);
        publishSolo("399", 1, null);
        assertThat(moves().getFirst().from()).isEqualTo("2027-02-28");
        assertThat(moves().getFirst().over()).containsExactly(PlanFeature.DOCTORS);
        Long outdated = solo().versions().getLast().id();
        assertRefused("versionchanged", () -> packages.move(solo().id(), new MoveClinicsVM(outdated, Set.of(id), "x")));
        move();
        runJobOn(LocalDate.of(2027, 2, 28));
        assertThat(now().price()).as("not paid yet").isEqualByComparingTo("399");
        assertThat(now().doctors()).as("nobody is removed").isEqualTo(2);
    }

    // --- Exceptions and switches ---

    @Test
    void anExceptionCountsUntilItsLastDay() {
        activeOnSolo();
        add(MemberRole.DOCTOR, 1);
        assertRefused("notinpackage", () -> add(MemberRole.DOCTOR, 2));
        features.addException(id, new EntitlementExceptionVM(PlanFeature.DOCTORS, true, 2, LocalDate.of(2027, 2, 20), "locum"));
        add(MemberRole.DOCTOR, 2);
        assertThat(doctors().source()).isEqualTo(EntitlementEx.Source.EXCEPTION);
        assertThat(doctors().exception().reason()).isEqualTo("locum");
        assertThat(doctors().inUse()).isEqualTo(2);

        on(LocalDate.of(2027, 2, 20));
        assertThat(doctors().maximum()).isEqualTo(2);
        on(LocalDate.of(2027, 2, 21));
        assertThat(doctors().maximum()).isEqualTo(1);
        assertThat(now().doctors()).isEqualTo(2);
        assertRefused("notinpackage", () -> add(MemberRole.DOCTOR, 3));
    }

    @Test
    void anExceptionCanBeReplacedAndEnded() {
        activeOnSolo();
        features.addException(id, new EntitlementExceptionVM(PlanFeature.DOCTORS, true, 2, null, "first"));
        features.addException(id, new EntitlementExceptionVM(PlanFeature.DOCTORS, true, null, null, "second"));
        assertThat(doctors().maximum()).isNull();
        Long exception = doctors().exception().id();
        assertThatThrownBy(() -> features.endException(clinicId, exception, "x")).isInstanceOf(ResponseStatusException.class);
        features.endException(id, exception, "done");
        assertThat(doctors().source()).isEqualTo(EntitlementEx.Source.PACKAGE);
        assertRefused("invalidday", () ->
            features.addException(id, new EntitlementExceptionVM(PlanFeature.DOCTORS, true, 2, SIGNUP, "past"))
        );
        assertRefused("invalidvalues", () ->
            features.addException(id, new EntitlementExceptionVM(PlanFeature.BRANCH_MANAGER, true, 2, null, "x"))
        );
    }

    @Test
    void operationsCanGiveAtMostThirtyDays() {
        loginAs("ops", "ROLE_OPS");
        assertRefused("exceptiontoolong", () ->
            features.addException(id, new EntitlementExceptionVM(PlanFeature.DOCTORS, true, 2, null, "x"))
        );
        assertRefused("exceptiontoolong", () ->
            features.addException(id, new EntitlementExceptionVM(PlanFeature.DOCTORS, true, 2, SIGNUP.plusDays(31), "x"))
        );
        features.addException(id, new EntitlementExceptionVM(PlanFeature.DOCTORS, true, 2, SIGNUP.plusDays(30), "x"));
        assertThat(doctors().maximum()).isEqualTo(2);
    }

    @Test
    void aSwitchWinsOverThePackage() {
        assertThat(shown()).contains(PlanFeature.ALL_BRANCHES_DASHBOARD);
        entitlements.require(id, PlanFeature.ALL_BRANCHES_DASHBOARD);
        features.setSwitch(PlanFeature.ALL_BRANCHES_DASHBOARD, new FeatureSwitchVM(SwitchMode.OFF, null, "broken"));
        assertThat(shown()).doesNotContain(PlanFeature.ALL_BRANCHES_DASHBOARD);
        assertRefused("notinpackage", () -> entitlements.require(id, PlanFeature.ALL_BRANCHES_DASHBOARD));

        features.setSwitch(PlanFeature.ALL_BRANCHES_DASHBOARD, new FeatureSwitchVM(SwitchMode.CHOSEN, Set.of(clinicId), "pilot"));
        assertThat(shown()).doesNotContain(PlanFeature.ALL_BRANCHES_DASHBOARD);
        features.setSwitch(PlanFeature.ALL_BRANCHES_DASHBOARD, new FeatureSwitchVM(SwitchMode.CHOSEN, Set.of(id), "pilot"));
        assertThat(shown()).contains(PlanFeature.ALL_BRANCHES_DASHBOARD);
        assertThat(features.list())
            .filteredOn(f -> f.feature() == PlanFeature.ALL_BRANCHES_DASHBOARD)
            .flatExtracting(FeatureDtoEx::clinics)
            .extracting("id")
            .containsExactly(id);
        assertRefused("noswitch", () -> features.setSwitch(PlanFeature.DOCTORS, new FeatureSwitchVM(SwitchMode.OFF, null, "x")));
        assertRefused("noclinics", () ->
            features.setSwitch(PlanFeature.ALL_BRANCHES_DASHBOARD, new FeatureSwitchVM(SwitchMode.CHOSEN, Set.of(), "x"))
        );
    }

    // --- Trial and grace ---

    @Test
    void aTrialKeepsItsEndAndNewClinicsGetTheNewLength() {
        features.setSettings(new SubscriptionSettingsVM(30, 7, "campaign"));
        assertThat(now().coveredUntil()).isEqualTo(TRIAL_END);
        ClinicSignupVM vm = new ClinicSignupVM();
        vm.setOwnerFullName("Later owner");
        vm.setOwnerPhone("01055500978");
        vm.setPassword("a-password-1");
        vm.setClinicName("Later");
        assertThat(team.get(onboarding.signup(vm).clinicId()).subscription().coveredUntil()).isEqualTo(SIGNUP.plusDays(30));
    }

    @Test
    void aLongerGraceHelpsAtOnceAndAShorterOneWaitsForTheNextPeriod() {
        choose("SOLO");
        runJobOn(TRIAL_END);
        assertThat(now().graceUntil()).isEqualTo(TRIAL_END.plusDays(7));
        features.setSettings(new SubscriptionSettingsVM(14, 10, "holidays"));
        assertThat(now().graceUntil()).isEqualTo(TRIAL_END.plusDays(10));
        features.setSettings(new SubscriptionSettingsVM(14, 3, "back"));
        assertThat(now().graceUntil()).isEqualTo(TRIAL_END.plusDays(10));
        pay();
        runJobOn(LocalDate.of(2027, 2, 28));
        assertThat(now().graceUntil()).isEqualTo("2027-03-03");
    }

    @Test
    void appVersionsMustMakeSense() {
        features.setAppRelease(AppPlatform.ANDROID, new AppReleaseVM("1.9.0", "1.10.0"));
        assertRefused("invalidversions", () -> features.setAppRelease(AppPlatform.ANDROID, new AppReleaseVM("1.10.0", "1.9.0")));
        assertRefused("invalidversions", () -> features.setAppRelease(AppPlatform.ANDROID, new AppReleaseVM("1.10.0", null)));
        assertThat(features.appReleases()).contains(new AppReleaseDtoEx(AppPlatform.ANDROID, "1.9.0", "1.10.0"));
    }

    // --- Helpers ---

    private static void loginAs(String login, String role) {
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(login, "", List.of(new SimpleGrantedAuthority(role)))
        );
    }

    private void on(LocalDate day) {
        doReturn(day).when(clock).today();
    }

    private void runJobOn(LocalDate day) {
        on(day);
        em.flush();
        job.run();
    }

    private Long newClinic() {
        AddClinicVM vm = new AddClinicVM();
        vm.setName("Subscriber");
        Long created = onboarding.addClinicForCurrentUser(vm).clinicId();
        em.flush();
        // The fixture's owner, who is an admin of ClinicOS as well here.
        loginAs(SecurityContextHolder.getContext().getAuthentication().getName(), "ROLE_ADMIN");
        return created;
    }

    private void choose(String code) {
        owner.choosePlan(id, packageOnSale(code).getId());
    }

    private void activeOnSolo() {
        choose("SOLO");
        runJobOn(TRIAL_END);
        pay();
        assertThat(now().coveredUntil()).isEqualTo("2027-02-28");
    }

    private SubscriptionDtoEx now() {
        return team.get(id).subscription();
    }

    private void pay() {
        SubscriptionInvoiceDtoEx invoice = now().invoices().getFirst();
        team.recordPayment(id, invoice.id(), new SubscriptionPaymentVM(SubscriptionPaymentMethod.CASH, invoice.totalAmount(), null));
    }

    private AdminSubscriptionDtoEx.Feature doctors() {
        return team
            .get(id)
            .features()
            .stream()
            .filter(f -> f.feature() == PlanFeature.DOCTORS)
            .findFirst()
            .orElseThrow();
    }

    private List<PlanFeature> shown() {
        em.flush();
        return me
            .me()
            .memberships()
            .stream()
            .filter(m -> m.clinicId().equals(id))
            .findFirst()
            .orElseThrow()
            .features();
    }

    private PackageDtoEx byCode(String code) {
        return packages
            .list()
            .stream()
            .filter(p -> p.code().equals(code))
            .findFirst()
            .orElseThrow();
    }

    private PackageDtoEx solo() {
        return byCode("SOLO");
    }

    private static PackageDraftVM draft(Integer revision, String price, Integer doctors) {
        List<PackageDraftVM.Value> values = Arrays.stream(PlanFeature.values())
            .map(f -> new PackageDraftVM.Value(f, f != PlanFeature.BRANCH_MANAGER, valueOf(f, doctors)))
            .toList();
        return new PackageDraftVM(revision, "سولو", "Solo", BillingInterval.MONTHLY, new BigDecimal(price), values);
    }

    private static Integer valueOf(PlanFeature feature, Integer doctors) {
        return feature == PlanFeature.DOCTORS ? doctors : feature == PlanFeature.BRANCHES ? 2 : null;
    }

    private void publishSolo(String price, Integer doctors, LocalDate from) {
        PackageDtoEx saved = packages.saveDraft(solo().id(), draft(null, price, doctors));
        packages.publish(saved.id(), new PublishPackageVM(saved.versions().getFirst().revision(), from));
    }

    private List<PackageMoveDtoEx> moves() {
        em.flush();
        return packages
            .moves(solo().id())
            .stream()
            .filter(m -> m.clinicId().equals(id))
            .toList();
    }

    private void move() {
        packages.move(solo().id(), new MoveClinicsVM(solo().versions().getFirst().id(), Set.of(id), "x"));
    }

    private Long add(MemberRole role, int number) {
        AddStaffVM vm = new AddStaffVM();
        vm.setRole(role);
        vm.setFullName("Staff " + number);
        vm.setPhone("0105550096" + number);
        vm.setPassword("password-" + number);
        Long memberId = staff.addStaff(id, vm).memberId();
        em.flush();
        return memberId;
    }

    private static void assertRefused(String key, ThrowingCallable call) {
        assertThatThrownBy(call).isInstanceOfSatisfying(BadRequestAlertException.class, e -> assertThat(e.getErrorKey()).isEqualTo(key));
    }
}
