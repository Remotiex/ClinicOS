package com.remotiex.clinicos.service.ex;

import static com.remotiex.clinicos.domain.enumeration.SubscriptionInvoiceStatus.OPEN;
import static com.remotiex.clinicos.domain.enumeration.SubscriptionInvoiceStatus.PAID;
import static com.remotiex.clinicos.domain.enumeration.SubscriptionInvoiceStatus.VOIDED;
import static com.remotiex.clinicos.domain.enumeration.SubscriptionStatus.ACTIVE;
import static com.remotiex.clinicos.domain.enumeration.SubscriptionStatus.COMPED;
import static com.remotiex.clinicos.domain.enumeration.SubscriptionStatus.PAST_DUE;
import static com.remotiex.clinicos.domain.enumeration.SubscriptionStatus.READ_ONLY;
import static com.remotiex.clinicos.domain.enumeration.SubscriptionStatus.TRIALING;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.matches;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import com.remotiex.clinicos.domain.*;
import com.remotiex.clinicos.domain.enumeration.*;
import com.remotiex.clinicos.repository.ex.SubscriptionPlanRepositoryEx;
import com.remotiex.clinicos.service.ex.dto.*;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.web.server.ResponseStatusException;

/**
 * A clinic's life with ClinicOS. The fixture's own clinic has no subscription; {@code trial()} makes a new one, whose
 * owner is signed in. The clock is moved by hand.
 */
class SubscriptionExIT extends AbstractVisitExIT {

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
    private ClinicCopyServiceEx copies;

    @Autowired
    private AdminMonitoringServiceEx monitoring;

    @Autowired
    private SubscriptionPlanRepositoryEx plans;

    private Long id;

    @BeforeEach
    void trial() {
        on(SIGNUP);
        id = newClinic();
    }

    @Test
    void signupTrialInvoicePaymentAndRenewal() {
        assertThat(now().status()).isEqualTo(TRIALING);
        assertThat(now().plan().code()).isEqualTo("SOLO");
        assertThat(now().coveredUntil()).isEqualTo(TRIAL_END);
        assertThat(now().daysLeft()).isEqualTo(14);
        runJobOn(TRIAL_END.minusDays(8));
        assertThat(now().invoices()).isEmpty();

        runJobOn(TRIAL_END.minusDays(7));
        SubscriptionInvoiceDtoEx first = openInvoice();
        assertThat(first.firstDay()).isEqualTo("2027-01-31");
        assertThat(first.lastDay()).isEqualTo("2027-02-27");
        assertThat(first.netAmount()).isEqualByComparingTo("499");
        assertThat(first.vatAmount()).isEqualByComparingTo("69.86");
        assertThat(first.totalAmount()).isEqualByComparingTo("568.86");

        // Paid during the trial: no trial day is lost, and the month end comes back in March.
        pay(first);
        assertThat(now().status()).isEqualTo(ACTIVE);
        assertThat(now().coveredUntil()).isEqualTo("2027-02-28");
        runJobOn(LocalDate.of(2027, 2, 21));
        pay(openInvoice());
        assertThat(now().coveredUntil()).isEqualTo("2027-03-31");
        assertThat(now().invoices()).extracting(SubscriptionInvoiceDtoEx::status).containsExactly(PAID, PAID);
    }

    @Test
    void runningTheJobAgainChangesNothing() {
        for (LocalDate day : List.of(TRIAL_END.minusDays(7), TRIAL_END, TRIAL_END.plusDays(7), TRIAL_END.plusDays(60))) {
            runJobOn(day);
            AdminSubscriptionDtoEx once = team.get(id);
            runJobOn(day);
            assertThat(team.get(id)).isEqualTo(once);
        }
        assertThat(team.get(id).subscription().invoices()).hasSize(1);
    }

    @Test
    void anUnpaidClinicGetsAWeekThenBecomesReadOnly() {
        runJobOn(TRIAL_END);
        assertThat(now().status()).isEqualTo(PAST_DUE);
        assertThat(now().graceUntil()).isEqualTo(TRIAL_END.plusDays(7));
        assertThat(monitoring.attention())
            .filteredOn(a -> a.clinicId().equals(id) && a.kind() == AdminAttentionEx.Kind.SUBSCRIPTION_UNPAID)
            .extracting(AdminAttentionEx::since)
            .containsExactly(TRIAL_END);
        runJobOn(TRIAL_END.plusDays(6));
        assertThat(now().status()).isEqualTo(PAST_DUE);
        runJobOn(TRIAL_END.plusDays(7));
        assertThat(now().status()).isEqualTo(READ_ONLY);
    }

    @Test
    void payingInTheGraceWeekKeepsThePeriod() {
        runJobOn(TRIAL_END.plusDays(3));
        pay(openInvoice());
        assertThat(now().status()).isEqualTo(ACTIVE);
        assertThat(now().coveredUntil()).isEqualTo("2027-02-28");
    }

    @Test
    void payingWhileReadOnlyStartsANewPeriodToday() {
        runJobOn(TRIAL_END.plusDays(7));
        on(LocalDate.of(2027, 4, 10));
        pay(openInvoice());
        assertThat(now().status()).isEqualTo(ACTIVE);
        assertThat(now().coveredUntil()).isEqualTo("2027-05-10");
        assertThat(now().invoices().getFirst().firstDay()).isEqualTo("2027-04-10");
    }

    @Test
    void aPaymentMustMatchTheInvoiceAndIsTakenOnce() {
        runJobOn(TRIAL_END);
        SubscriptionInvoiceDtoEx invoice = openInvoice();
        assertRefused("wrongamount", () -> pay(invoice, SubscriptionPaymentMethod.CASH, "499", null));
        assertRefused("referencerequired", () -> pay(invoice, SubscriptionPaymentMethod.INSTAPAY, "568.86", " "));
        pay(invoice, SubscriptionPaymentMethod.INSTAPAY, "568.86", " IP-77 ");
        assertRefused("invoiceclosed", () -> pay(invoice));
        assertThat(now().invoices().getFirst())
            .extracting(SubscriptionInvoiceDtoEx::paymentMethod, SubscriptionInvoiceDtoEx::paymentReference)
            .containsExactly(SubscriptionPaymentMethod.INSTAPAY, "IP-77");
        em.flush();
        assertThat(
            em
                .createQuery("select count(e) from LedgerEntry e where e.clinic.id = :id", Long.class)
                .setParameter("id", id)
                .getSingleResult()
        )
            .as("the clinic's own ledger")
            .isZero();
    }

    @Test
    void anInvoiceOfAnotherClinicIsNotFound() {
        runJobOn(TRIAL_END);
        SubscriptionInvoiceDtoEx invoice = openInvoice();
        Long other = newClinic();
        assertThatThrownBy(() -> team.voidInvoice(other, invoice.id(), "x")).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void theNextInvoiceCanBeIssuedEarlyButOnlyOnce() {
        team.issueNextInvoice(id, "wants to pay now");
        assertRefused("invoiceopen", () -> team.issueNextInvoice(id, "again"));
        pay(openInvoice());
        assertThat(now().coveredUntil()).isEqualTo("2027-02-28");
    }

    // --- Plans ---

    @Test
    void anOwnerChoosesAPlanOnlyBeforePaying() {
        runJobOn(TRIAL_END.minusDays(3));
        Long before = openInvoice().id();
        owner.choosePlan(id, plan("CLINIC").getId());
        assertThat(openInvoice().id()).isNotEqualTo(before);
        assertThat(openInvoice().totalAmount()).isEqualByComparingTo("1138.86");
        assertRefused("sameplan", () -> owner.choosePlan(id, plan("CLINIC").getId()));

        pay(openInvoice());
        assertThat(now().canChangePlan()).isFalse();
        assertRefused("planinuse", () -> owner.choosePlan(id, plan("SOLO").getId()));
    }

    @Test
    void onlyTheOwnerSeesTheSubscription() {
        Long doctorId = add(MemberRole.DOCTOR, 1);
        loginAs(em.find(ClinicMember.class, doctorId).getUserProfile().getInternalUser().getLogin());
        assertThatThrownBy(() -> owner.get(id)).isInstanceOfSatisfying(ResponseStatusException.class, e ->
            assertThat(e.getStatusCode().value()).isEqualTo(403)
        );
        assertThatThrownBy(() -> owner.choosePlan(id, plan("CLINIC").getId())).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void anOwnerCannotChooseACustomPlan() {
        team.changePlan(id, custom("2500", 8));
        Long customId = now().plan().id();
        assertThat(now().plans()).extracting(SubscriptionPlanDtoEx::code).containsExactly("SOLO", "CLINIC");
        Long other = newClinic();
        assertThatThrownBy(() -> owner.choosePlan(other, customId)).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void anUpgradeStartsOnceTheDifferenceIsPaid() {
        activeUntilEndOfFebruary();
        on(LocalDate.of(2027, 2, 14)); // 14 of 28 days left
        team.changePlan(id, to("CLINIC"));
        assertThat(now().plan().code()).isEqualTo("SOLO");
        assertThat(openInvoice().kind()).isEqualTo(SubscriptionInvoiceKind.UPGRADE);
        assertThat(openInvoice().netAmount()).isEqualByComparingTo("250");

        pay(openInvoice());
        assertThat(now().plan().code()).isEqualTo("CLINIC");
        assertThat(now().coveredUntil()).isEqualTo("2027-02-28");
        runJobOn(LocalDate.of(2027, 2, 21));
        assertThat(openInvoice().netAmount()).isEqualByComparingTo("999");
    }

    @Test
    void anUpgradeIsPricedAgainWhenTheNextMonthIsPaidFirst() {
        activeUntilEndOfFebruary();
        runJobOn(LocalDate.of(2027, 2, 21));
        team.changePlan(id, to("CLINIC"));
        pay(open(SubscriptionInvoiceKind.RENEWAL));
        // 7 days of February and all 31 to the end of March, at the rate of the last period.
        assertThat(open(SubscriptionInvoiceKind.UPGRADE).netAmount()).isEqualByComparingTo("612.90");
    }

    @Test
    void anUnpaidUpgradeEndsWithThePeriodOrByHand() {
        activeUntilEndOfFebruary();
        on(LocalDate.of(2027, 2, 14));
        team.changePlan(id, to("CLINIC"));
        team.voidInvoice(id, openInvoice().id(), "changed their mind");
        assertThat(now().invoices()).extracting(SubscriptionInvoiceDtoEx::status).containsExactly(PAID);

        team.changePlan(id, to("CLINIC"));
        runJobOn(LocalDate.of(2027, 2, 28));
        assertThat(openInvoice().kind()).isEqualTo(SubscriptionInvoiceKind.RENEWAL);
        assertThat(openInvoice().plan().code()).isEqualTo("SOLO");
        assertRefused("renewalinvoice", () -> team.voidInvoice(id, openInvoice().id(), "x"));
        assertThat(team.get(id).subscription().invoices())
            .filteredOn(i -> i.status() == VOIDED)
            .hasSize(2);
    }

    @Test
    void aDowngradeWaitsForThePeriodAndHoldsItsLimitsFromNow() {
        team.changePlan(id, to("CLINIC"));
        activeUntilEndOfFebruary();
        team.changePlan(id, to("SOLO"));
        assertThat(now().plan().code()).isEqualTo("CLINIC");
        assertThat(now().nextPlan().code()).isEqualTo("SOLO");
        assertThat(now().nextPlanFrom()).isEqualTo("2027-02-28");
        add(MemberRole.DOCTOR, 1);
        assertRefused("planlimit", () -> add(MemberRole.DOCTOR, 2));

        runJobOn(LocalDate.of(2027, 2, 21));
        assertThat(openInvoice().netAmount()).isEqualByComparingTo("499");
        pay(openInvoice());
        assertThat(now().plan().code()).as("until the period ends").isEqualTo("CLINIC");
        assertRefused("nextplanpaid", () -> team.changePlan(id, to("CLINIC")));
        runJobOn(LocalDate.of(2027, 2, 28));
        assertThat(now().plan().code()).isEqualTo("SOLO");
        assertThat(now().price()).isEqualByComparingTo("499");
        assertThat(now().nextPlan()).isNull();
    }

    @Test
    void aScheduledDowngradeCanBeUndone() {
        team.changePlan(id, to("CLINIC"));
        activeUntilEndOfFebruary();
        team.changePlan(id, to("SOLO"));
        runJobOn(LocalDate.of(2027, 2, 21));
        team.changePlan(id, to("CLINIC"));
        assertThat(now().nextPlan()).isNull();
        assertThat(openInvoice().netAmount()).isEqualByComparingTo("999");
    }

    @Test
    void aPriceIncreaseDoesNotReachAnExistingClinic() {
        plan("SOLO").setPrice(new BigDecimal("599"));
        em.flush();
        runJobOn(TRIAL_END);
        assertThat(openInvoice().netAmount()).isEqualByComparingTo("499");
    }

    @Test
    void aCustomPlanCanBeYearly() {
        team.changePlan(id, new SupportPlanVM(null, customTerms(BillingInterval.YEARLY, "20000", 8), "big clinic"));
        runJobOn(TRIAL_END);
        pay(openInvoice());
        assertThat(now().coveredUntil()).isEqualTo("2028-01-31");
        assertRefused("invalidplan", () -> team.changePlan(id, new SupportPlanVM(null, null, "x")));
    }

    // --- Staff limits ---

    @Test
    void staffMustFitThePlan() {
        Long doctorId = add(MemberRole.DOCTOR, 1);
        assertRefused("planlimit", () -> add(MemberRole.DOCTOR, 2));
        add(MemberRole.RECEPTIONIST, 3);
        add(MemberRole.RECEPTIONIST, 4);
        assertRefused("planlimit", () -> add(MemberRole.RECEPTIONIST, 5));
        assertThat(now().doctors()).isEqualTo(1);
        assertThat(now().receptionists()).isEqualTo(2);

        setStatus(doctorId, MemberStatus.DEACTIVATED);
        add(MemberRole.DOCTOR, 2);
        assertRefused("planlimit", () -> setStatus(doctorId, MemberStatus.ACTIVE));
        team.changePlan(id, to("CLINIC"));
        setStatus(doctorId, MemberStatus.ACTIVE);
        assertRefused("stafftoomany", () -> team.changePlan(id, to("SOLO")));
    }

    @Test
    void aBranchHasNoSecondTrialAndTakesTheSamePlanSoStaffCanBeCopied() {
        team.changePlan(id, to("CLINIC"));
        add(MemberRole.DOCTOR, 1);
        add(MemberRole.DOCTOR, 2);
        Long first = id;
        id = newClinic();
        assertThat(now().status()).isEqualTo(PAST_DUE);
        assertThat(now().plan().code()).isEqualTo("CLINIC");
        assertThat(openInvoice().firstDay()).isEqualTo(SIGNUP);
        assertThat(copies.copy(id, first, copyStaff()).staff()).hasSize(2);
        assertThat(now().doctors()).isEqualTo(2);
    }

    @Test
    void copiedStaffMustFitToo() {
        team.changePlan(id, to("CLINIC"));
        add(MemberRole.DOCTOR, 1);
        add(MemberRole.DOCTOR, 2);
        Long first = id;
        id = newClinic();
        owner.choosePlan(id, plan("SOLO").getId());
        assertRefused("planlimit", () -> copies.copy(id, first, copyStaff()));
    }

    // --- What the team can give ---

    @Test
    void aTrialCanBeExtendedUntilTheFirstPayment() {
        team.extendTrial(id, LocalDate.of(2027, 2, 10), "holiday");
        assertThat(now().coveredUntil()).isEqualTo("2027-02-10");
        assertRefused("invaliddate", () -> team.extendTrial(id, LocalDate.of(2027, 2, 1), "shorter"));
        assertRefused("invaliddate", () -> team.extendTrial(id, SIGNUP.plusDays(91), "too long"));

        runJobOn(LocalDate.of(2027, 2, 20));
        assertThat(now().status()).isEqualTo(READ_ONLY);
        team.extendTrial(id, LocalDate.of(2027, 3, 20), "came back");
        assertThat(now().status()).isEqualTo(TRIALING);
        assertThat(now().invoices()).isEmpty();

        team.issueNextInvoice(id, "pays");
        pay(openInvoice());
        assertRefused("notintrial", () -> team.extendTrial(id, LocalDate.of(2027, 5, 1), "x"));
    }

    @Test
    void aFreePeriodEndsLikeAnyOther() {
        runJobOn(TRIAL_END);
        team.comp(id, LocalDate.of(2027, 6, 1), "pilot");
        assertThat(now().status()).isEqualTo(COMPED);
        assertThat(now().invoices()).isEmpty();
        assertRefused("invaliddate", () -> team.comp(id, LocalDate.of(2027, 5, 1), "shorter"));
        runJobOn(LocalDate.of(2027, 5, 25));
        assertThat(openInvoice().firstDay()).isEqualTo("2027-06-01");
        runJobOn(LocalDate.of(2027, 6, 1));
        assertThat(now().status()).isEqualTo(PAST_DUE);
    }

    @Test
    void cancellingKeepsThePaidTimeAndResumingAsksForANewPayment() {
        activeUntilEndOfFebruary();
        runJobOn(LocalDate.of(2027, 2, 21));
        team.cancel(id, "closing");
        assertRefused("subscriptioncancelled", () -> team.cancel(id, "again"));
        assertRefused("subscriptioncancelled", () -> team.issueNextInvoice(id, "x"));
        assertThat(now().status()).isEqualTo(ACTIVE);
        assertThat(now().invoices()).noneMatch(i -> i.status() == OPEN);
        runJobOn(LocalDate.of(2027, 2, 28));
        assertThat(now().status()).isEqualTo(READ_ONLY);

        on(LocalDate.of(2027, 3, 10));
        team.resume(id, "back");
        assertThat(openInvoice().firstDay()).isEqualTo("2027-03-10");
        pay(openInvoice());
        assertThat(now().coveredUntil()).isEqualTo("2027-04-10");
    }

    @Test
    void everyChangeByTheTeamIsAudited() {
        team.changePlan(id, to("CLINIC"));
        team.issueNextInvoice(id, "asked for it");
        pay(openInvoice());
        em.flush();
        assertThat(monitoring.audit(id, PageRequest.of(0, 20)))
            .extracting(AdminAuditEntryEx::action, AdminAuditEntryEx::reason)
            .containsExactly(
                org.assertj.core.api.Assertions.tuple("PAYMENT", null),
                org.assertj.core.api.Assertions.tuple("INVOICE", "asked for it"),
                org.assertj.core.api.Assertions.tuple("PLAN", "test")
            );
        assertThat(team.get(id).history())
            .extracting(AdminSubscriptionDtoEx.Event::type)
            .containsExactly(
                SubscriptionEventType.PAID,
                SubscriptionEventType.INVOICED,
                SubscriptionEventType.PLAN_CHANGED,
                SubscriptionEventType.STARTED
            );
    }

    @Test
    void theTeamHearsAboutUpgradesCancellationsAndLostClinics() {
        activeUntilEndOfFebruary();
        clearInvocations(slack);
        on(TRIAL_END.plusDays(1));
        team.changePlan(id, custom("2000", 5));
        team.voidInvoice(id, open(SubscriptionInvoiceKind.UPGRADE).id(), "wrong <!channel>\nplan");
        verify(slack).send(matches("(?s).*Invoice voided.*Reason: wrong &lt;!channel&gt; plan"));
        team.changePlan(id, custom("2000", 5));
        pay(open(SubscriptionInvoiceKind.UPGRADE));
        verify(slack).send(matches("(?s).*Upgrade paid.*Custom, monthly.*Paid by: Cash.*"));
        team.cancel(id, "closing down");
        verify(slack).send(matches("(?s).*Subscription cancelled.*Works until: 2027-02-27.*Reason: closing down"));
        runJobOn(LocalDate.of(2027, 2, 28));
        verify(slack).send(matches("(?s).*read-only.*The subscription was cancelled"));
        verifyNoMoreInteractions(slack);
    }

    // --- Helpers ---

    private static void loginAs(String login) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(login, "", List.of()));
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
        return created;
    }

    private void activeUntilEndOfFebruary() {
        on(TRIAL_END);
        team.get(id);
        runJobOn(TRIAL_END);
        pay(openInvoice());
        assertThat(now().coveredUntil()).isEqualTo("2027-02-28");
    }

    private SubscriptionDtoEx now() {
        return owner.get(id);
    }

    private SubscriptionInvoiceDtoEx openInvoice() {
        List<SubscriptionInvoiceDtoEx> open = now()
            .invoices()
            .stream()
            .filter(i -> i.status() == OPEN)
            .toList();
        assertThat(open).hasSize(1);
        return open.getFirst();
    }

    private SubscriptionInvoiceDtoEx open(SubscriptionInvoiceKind kind) {
        return now()
            .invoices()
            .stream()
            .filter(i -> i.status() == OPEN && i.kind() == kind)
            .findFirst()
            .orElseThrow();
    }

    private void pay(SubscriptionInvoiceDtoEx invoice) {
        pay(invoice, SubscriptionPaymentMethod.CASH, invoice.totalAmount().toPlainString(), null);
    }

    private void pay(SubscriptionInvoiceDtoEx invoice, SubscriptionPaymentMethod method, String amount, String reference) {
        team.recordPayment(id, invoice.id(), new SubscriptionPaymentVM(method, new BigDecimal(amount), reference));
    }

    private SubscriptionPlan plan(String code) {
        return plans
            .findByIsPublicTrueOrderByPriceAsc()
            .stream()
            .filter(p -> p.getCode().equals(code))
            .findFirst()
            .orElseThrow();
    }

    private SupportPlanVM to(String code) {
        return new SupportPlanVM(plan(code).getId(), null, "test");
    }

    private static SupportPlanVM custom(String price, int doctors) {
        return new SupportPlanVM(null, customTerms(BillingInterval.MONTHLY, price, doctors), "test");
    }

    private static SupportPlanVM.Custom customTerms(BillingInterval interval, String price, int doctors) {
        return new SupportPlanVM.Custom(interval, new BigDecimal(price), doctors, null);
    }

    private Long add(MemberRole role, int number) {
        AddStaffVM vm = new AddStaffVM();
        vm.setRole(role);
        vm.setFullName("Staff " + number);
        vm.setPhone("0105550095" + number);
        vm.setPassword("password-" + number);
        Long memberId = staff.addStaff(id, vm).memberId();
        em.flush();
        return memberId;
    }

    private void setStatus(Long memberId, MemberStatus status) {
        StaffStatusVM vm = new StaffStatusVM();
        vm.setStatus(status);
        staff.setStatus(id, memberId, vm);
        em.flush();
    }

    private static CopyClinicVM copyStaff() {
        CopyClinicVM vm = new CopyClinicVM();
        vm.setSections(Set.of(CopyClinicVM.Section.STAFF));
        return vm;
    }

    private static void assertRefused(String key, ThrowingCallable call) {
        assertThatThrownBy(call).isInstanceOfSatisfying(BadRequestAlertException.class, e -> assertThat(e.getErrorKey()).isEqualTo(key));
    }
}
