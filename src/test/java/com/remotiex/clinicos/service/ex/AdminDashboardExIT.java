package com.remotiex.clinicos.service.ex;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doReturn;

import com.remotiex.clinicos.domain.*;
import com.remotiex.clinicos.domain.enumeration.*;
import com.remotiex.clinicos.service.ex.dto.AdminDashboardEx;
import com.remotiex.clinicos.service.ex.dto.SubscriptionInvoiceDtoEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.AddClinicVM;
import com.remotiex.clinicos.web.rest.ex.vm.SubscriptionPaymentVM;
import com.remotiex.clinicos.web.rest.ex.vm.SupportPlanVM;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

/** Every test compares with the figures before it, in case the database holds clinics of its own. */
class AdminDashboardExIT extends AbstractVisitExIT {

    @MockitoSpyBean
    private ClinicClockEx clock;

    @Autowired
    private AdminDashboardServiceEx dashboard;

    @Autowired
    private ClinicOnboardingServiceEx onboarding;

    @Autowired
    private AdminSubscriptionServiceEx team;

    @Autowired
    private SubscriptionJobEx job;

    private LocalDate day;
    private AdminDashboardEx before;

    @BeforeEach
    void start() {
        day = clock.today();
        shift.setDate(day);
        before = count();
    }

    // --- Growth and usage ---

    @Test
    void aNewClinicIsFollowedToItsFirstBooking() {
        save(
            new ShiftTemplate()
                .clinic(clinic)
                .doctorMember(doctor)
                .weekday(0)
                .startTime("09:00")
                .endTime("12:00")
                .capacity(5)
                .bookingMode(BookingMode.NUMBER)
                .active(true)
        );
        assertThat(count().growth().ready()).isEqualTo(before.growth().ready() + 1);
        assertThat(count().growth().booked()).isEqualTo(before.growth().booked());

        event(Instant.now());
        assertThat(count().growth().booked()).isEqualTo(before.growth().booked() + 1);
        assertThat(count().growth().active()).isEqualTo(before.growth().active() + 1);

        clinic.setCreatedAt(Instant.now().minus(Duration.ofDays(60)));
        AdminDashboardEx.Growth old = count().growth();
        assertThat(old.total()).isEqualTo(before.growth().total());
        assertThat(old.created()).isEqualTo(before.growth().created() - 1);
        assertThat(old.booked()).isEqualTo(before.growth().booked());
        assertThat(old.active()).isEqualTo(before.growth().active() + 1);
    }

    @Test
    void aClinicCountsOnceInEachWeekItWasActive() {
        event(clock.startOfDay(day.minusDays(6)));
        event(clock.startOfDay(day.minusDays(6)));
        event(clock.startOfDay(day.minusDays(6)).minusSeconds(1));
        assertThat(before.weeks()).hasSize(AdminDashboardServiceEx.WEEKS);
        assertThat(before.weeks().getLast().to()).isEqualTo(day);
        assertThat(weekGrowth(0)).isEqualTo(1);
        assertThat(weekGrowth(1)).isEqualTo(1);
        assertThat(weekGrowth(2)).isZero();
    }

    @Test
    void visitsNoShowsAndPaymentsAreCounted() {
        done();
        em.flush();
        AdminDashboardEx.Usage unpaid = count().usage();
        assertThat(unpaid.visits()).isEqualTo(before.usage().visits() + 1);
        assertThat(unpaid.paidVisits()).isEqualTo(before.usage().paidVisits());

        Long payment = pay("300");
        em.flush();
        assertThat(count().usage().paidVisits()).isEqualTo(before.usage().paidVisits() + 1);
        correct(payment, "0");
        em.flush();
        assertThat(count().usage().paidVisits()).isEqualTo(before.usage().paidVisits());

        em.find(Booking.class, bookingId).setState(BookingState.NO_SHOW);
        em.flush();
        assertThat(count().usage().noShows()).isEqualTo(before.usage().noShows() + 1);
        assertThat(count().usage().bookings()).isEqualTo(before.usage().bookings());
        shift.setDate(day.plusDays(1));
        em.flush();
        assertThat(count().usage().bookings())
            .as("tomorrow's")
            .isEqualTo(before.usage().bookings() - 1);
    }

    @Test
    void theTotalIsHiddenUntilItCannotGiveOneClinicAway() {
        correct(pay("300"), "250");
        em.flush();
        assertThat(count().usage().recorded()).isNull();
        otherClinicRecords("second", "100");
        assertThat(count().usage().recorded()).isNull();
        otherClinicRecords("third", "40");
        assertThat(count().usage().recorded()).as("each payment once, as corrected").isEqualByComparingTo("390");
    }

    // --- Revenue ---

    @Test
    void aTrialBecomesRevenueWhenItIsPaid() {
        Long id = newClinic();
        AdminDashboardEx.Revenue trial = count().revenue();
        assertThat(trial.trialsStarted()).isEqualTo(before.revenue().trialsStarted() + 1);
        assertThat(count().recurring()).isEqualTo(before.recurring());
        assertThat(solo(trial).trialing()).isEqualTo(solo(before.revenue()).trialing() + 1);

        payNext(id);
        AdminDashboardEx.Revenue paid = count().revenue();
        assertThat(paid.converted()).isEqualTo(before.revenue().converted() + 1);
        assertThat(count().recurring().monthly().subtract(before.recurring().monthly())).isEqualByComparingTo("499");
        assertThat(paid.received().subtract(before.revenue().received())).isEqualByComparingTo("568.86");

        payNext(id);
        assertThat(count().revenue().converted()).as("a renewal is not a conversion").isEqualTo(paid.converted());
    }

    @Test
    void aSecondClinicIsNotATrial() {
        newClinic();
        Long second = newClinic();
        assertThat(team.get(second).subscription().status()).isEqualTo(SubscriptionStatus.PAST_DUE);
        AdminDashboardEx.Revenue both = count().revenue();
        assertThat(both.trialsStarted()).isEqualTo(before.revenue().trialsStarted() + 1);
        assertThat(solo(both).pastDue()).isEqualTo(solo(before.revenue()).pastDue() + 1);

        pay(second, team.get(second).subscription().invoices().getFirst());
        assertThat(count().revenue().converted()).isEqualTo(before.revenue().converted());
        assertThat(count().revenue().received().subtract(before.revenue().received())).isEqualByComparingTo("568.86");
    }

    @Test
    void onlyAClinicThatPaidBeforeOwesMoney() {
        Long id = newClinic();
        on(day.plusDays(14));
        advanceByJob();
        assertThat(count().revenue().unpaid()).as("a trial that ended").isEqualByComparingTo(before.revenue().unpaid());

        pay(id, team.get(id).subscription().invoices().getFirst());
        on(team.get(id).subscription().coveredUntil().minusDays(1));
        advanceByJob();
        assertThat(count().revenue().unpaid()).as("invoiced, not due yet").isEqualByComparingTo(before.revenue().unpaid());
        on(team.get(id).subscription().coveredUntil());
        advanceByJob();
        assertThat(count().revenue().unpaid().subtract(before.revenue().unpaid())).isEqualByComparingTo("568.86");
        assertThat(count().revenue().unpaidClinics()).isEqualTo(before.revenue().unpaidClinics() + 1);
    }

    @Test
    void aYearlyPriceCountsByTheMonthAndCustomPlansAreOneRow() {
        Long id = newClinic();
        team.changePlan(id, new SupportPlanVM(null, new SupportPlanVM.Custom(BillingInterval.YEARLY, new BigDecimal("12000"), 5), "x"));
        payNext(id);
        AdminDashboardEx.Revenue revenue = count().revenue();
        assertThat(count().recurring().monthly().subtract(before.recurring().monthly())).isEqualByComparingTo("1000");
        assertThat(revenue.plans())
            .filteredOn(p -> p.kind() == AdminDashboardEx.Plan.Kind.CUSTOM)
            .hasSize(1);
        assertThat(revenue.plans().getLast().kind()).isNotEqualTo(AdminDashboardEx.Plan.Kind.PUBLIC);
    }

    @Test
    void aLateCustomerCountsUntilItIsReadOnlyAndIsThenLost() {
        Long id = newClinic();
        payNext(id);
        team.issueNextInvoice(id, "x");
        LocalDate end = team.get(id).subscription().coveredUntil();
        on(end);
        advanceByJob();
        assertThat(team.get(id).subscription().status()).isEqualTo(SubscriptionStatus.PAST_DUE);
        assertThat(annual()).as("a week of grace").isEqualByComparingTo("5988");

        on(end.plusDays(7));
        advanceByJob();
        assertThat(team.get(id).subscription().status()).isEqualTo(SubscriptionStatus.READ_ONLY);
        assertThat(annual()).isZero();
        on(day);
        assertThat(period().added()).as("came and went in the period").isEqualByComparingTo(before.recurring().period().added());
        assertThat(period().lostCustomers()).isEqualTo(before.recurring().period().lostCustomers());

        happened(id, SubscriptionEventType.PAID, day.minusDays(40));
        assertThat(period().startCustomers()).isEqualTo(before.recurring().period().startCustomers() + 1);
        assertThat(period().lostCustomers()).isEqualTo(before.recurring().period().lostCustomers() + 1);
        assertThat(period().lost().subtract(before.recurring().period().lost())).isEqualByComparingTo("499");
    }

    @Test
    void aFreePeriodAndAnEndedTrialAreNoIncome() {
        Long id = newClinic();
        on(day.plusDays(14));
        advanceByJob();
        assertThat(team.get(id).subscription().status()).isEqualTo(SubscriptionStatus.PAST_DUE);
        assertThat(annual()).isZero();
        pay(id, team.get(id).subscription().invoices().getFirst());
        assertThat(annual()).isEqualByComparingTo("5988");
        team.comp(id, team.get(id).subscription().coveredUntil().plusDays(10), "x");
        assertThat(annual()).isZero();
    }

    @Test
    void eachMonthSaysWhatWasAddedAndWhatChanged() {
        Long id = newClinic();
        payNext(id);
        happened(id, SubscriptionEventType.STARTED, day.withDayOfMonth(1).minusMonths(2));
        happened(id, SubscriptionEventType.PAID, day.withDayOfMonth(1).minusMonths(2));
        SupportPlanVM.Custom dearer = new SupportPlanVM.Custom(BillingInterval.MONTHLY, new BigDecimal("999"), 5);
        team.changePlan(id, new SupportPlanVM(null, dearer, "x"));
        pay(id, team.get(id).subscription().invoices().getFirst());

        assertThat(before.recurring().months()).hasSize(AdminDashboardServiceEx.MONTHS);
        assertThat(month(2).added().subtract(monthBefore(2).added())).isEqualByComparingTo("499");
        assertThat(month(1).start().subtract(monthBefore(1).start())).isEqualByComparingTo("499");
        assertThat(month(1).added()).isEqualByComparingTo(monthBefore(1).added());
        assertThat(month(0).upgraded().subtract(monthBefore(0).upgraded())).isEqualByComparingTo("500");
        assertThat(month(0).end().subtract(monthBefore(0).end())).isEqualByComparingTo("999");
        assertThat(month(0).to()).isEqualTo(day);
        assertThat(month(1).to()).isEqualTo(day.withDayOfMonth(1).minusDays(1));

        // A smaller plan starts with the next period.
        SupportPlanVM.Custom smaller = new SupportPlanVM.Custom(BillingInterval.MONTHLY, new BigDecimal("300"), 5);
        team.changePlan(id, new SupportPlanVM(null, smaller, "x"));
        assertThat(annual()).isEqualByComparingTo("11988");
        SubscriptionEvent upgrade = last(id, SubscriptionEventType.PLAN_CHANGED);
        upgrade.setAt(clock.startOfDay(day.withDayOfMonth(1).minusMonths(1)));
        on(team.get(id).subscription().coveredUntil());
        advanceByJob();
        assertThat(annual()).isEqualByComparingTo("3600");
        on(day);
        assertThat(month(0).downgraded().subtract(monthBefore(0).downgraded())).isEqualByComparingTo("699");
    }

    @Test
    void aCancellationCountsUntilTheClinicResumes() {
        Long id = newClinic();
        team.cancel(id, "closing");
        em.flush();
        assertThat(count().revenue().cancelled()).isEqualTo(before.revenue().cancelled() + 1);
        team.resume(id, "stays");
        em.flush();
        assertThat(count().revenue().cancelled()).isEqualTo(before.revenue().cancelled());
    }

    @Test
    void declinedPaymentsCountAndRefundedOnesAreNotRevenue() {
        Long id = newClinic();
        payNext(id);
        SubscriptionPayment payment = em
            .createQuery("from SubscriptionPayment p where p.invoice.subscription.clinic.id = :id", SubscriptionPayment.class)
            .setParameter("id", id)
            .getSingleResult();
        payment.setReference("777");
        attempt(payment.getInvoice(), PaymobPurpose.CARD_CHARGE, PaymobStatus.DECLINED, "775");
        attempt(payment.getInvoice(), PaymobPurpose.CARD_CHARGE, PaymobStatus.DECLINED, "776");
        attempt(payment.getInvoice(), PaymobPurpose.SAVE_CARD, PaymobStatus.DECLINED, "778");
        AdminDashboardEx.Revenue revenue = count().revenue();
        assertThat(revenue.failedPayments()).isEqualTo(before.revenue().failedPayments() + 2);
        assertThat(revenue.failedClinics()).isEqualTo(before.revenue().failedClinics() + 1);

        attempt(payment.getInvoice(), PaymobPurpose.CARD_CHARGE, PaymobStatus.REFUNDED, "777");
        assertThat(count().revenue().received()).isEqualByComparingTo(before.revenue().received());
    }

    @Test
    void theResultIsKeptForAMoment() {
        AdminDashboardEx first = dashboard.recent(9);
        assertThat(dashboard.recent(9)).isSameAs(first);
        on(day.plusDays(1));
        assertThat(dashboard.recent(9).to()).isEqualTo(day.plusDays(1));
    }

    @Test
    void refusesALongPeriod() {
        for (int days : new int[] { 0, 93 }) {
            assertThatThrownBy(() -> dashboard.recent(days)).isInstanceOf(BadRequestAlertException.class);
        }
    }

    private BigDecimal annual() {
        return count().recurring().annual().subtract(before.recurring().annual());
    }

    private AdminDashboardEx.Change period() {
        return count().recurring().period();
    }

    private AdminDashboardEx.Change month(int monthsAgo) {
        return count()
            .recurring()
            .months()
            .get(AdminDashboardServiceEx.MONTHS - 1 - monthsAgo);
    }

    private AdminDashboardEx.Change monthBefore(int monthsAgo) {
        return before
            .recurring()
            .months()
            .get(AdminDashboardServiceEx.MONTHS - 1 - monthsAgo);
    }

    /** Moves the clinic's last event of a type to an earlier day. */
    private void happened(Long id, SubscriptionEventType type, LocalDate on) {
        last(id, type).setAt(clock.startOfDay(on));
        em.flush();
    }

    private SubscriptionEvent last(Long id, SubscriptionEventType type) {
        return em
            .createQuery(
                "from SubscriptionEvent e where e.subscription.clinic.id = :id and e.type = :type order by e.id desc",
                SubscriptionEvent.class
            )
            .setParameter("id", id)
            .setParameter("type", type)
            .setMaxResults(1)
            .getSingleResult();
    }

    private AdminDashboardEx count() {
        em.flush();
        return dashboard.count(30);
    }

    private void advanceByJob() {
        em.flush();
        job.run();
        em.flush();
    }

    private void on(LocalDate date) {
        doReturn(date).when(clock).today();
    }

    private long weekGrowth(int weeksAgo) {
        int index = AdminDashboardServiceEx.WEEKS - 1 - weeksAgo;
        return count().weeks().get(index).activeClinics() - before.weeks().get(index).activeClinics();
    }

    private void event(Instant at) {
        save(
            new BookingEvent()
                .clinic(clinic)
                .booking(em.find(Booking.class, bookingId))
                .toState(BookingState.CONFIRMED)
                .actorKind(ActorKind.USER)
                .at(at)
        );
    }

    private void otherClinicRecords(String slug, String amount) {
        Clinic other = save(
            new Clinic()
                .name(slug)
                .slug(slug)
                .confirmationMode(ConfirmationMode.AUTO)
                .queuePolicy(QueuePolicy.STRICT_NUMBER)
                .firstVisitFeeScope(FirstVisitFeeScope.NONE)
                .createdAt(Instant.now())
        );
        Payment payment = save(
            new Payment().clinic(other).booking(em.find(Booking.class, bookingId)).method(PaymentMethod.CASH).amount(new BigDecimal(amount))
        );
        ClinicMessage message = save(
            new ClinicMessage()
                .clinic(other)
                .channel(MessageChannel.SMS)
                .purpose("RECEIPT")
                .toPhone("201055500903")
                .cost(BigDecimal.ZERO)
                .status(MessageStatus.QUEUED)
                .createdAt(Instant.now())
        );
        save(
            new Receipt()
                .clinic(other)
                .payment(payment)
                .receiptNo(1L)
                .version(1)
                .amount(payment.getAmount())
                .publicToken("token-" + slug)
                .delivery(ReceiptDelivery.SMS)
                .message(message)
        );
    }

    private void attempt(SubscriptionInvoice invoice, PaymobPurpose purpose, PaymobStatus status, String transactionId) {
        save(
            new PaymobAttempt()
                .subscription(invoice.getSubscription())
                .invoice(invoice)
                .purpose(purpose)
                .status(status)
                .amount(invoice.getTotalAmount())
                .reference("test-" + transactionId)
                .paymobTransactionId(transactionId)
                .needsRefund(false)
                .startedAt(Instant.now())
        );
    }

    private Long newClinic() {
        AddClinicVM vm = new AddClinicVM();
        vm.setName("Subscriber");
        Long id = onboarding.addClinicForCurrentUser(vm).clinicId();
        // A further clinic starts on the last one's package.
        if (team.get(id).subscription().plan() == null) {
            team.changePlan(id, new SupportPlanVM(packageOnSale("SOLO").getId(), null, "x"));
        }
        em.flush();
        return id;
    }

    private void payNext(Long id) {
        team.issueNextInvoice(id, "pays early");
        pay(id, team.get(id).subscription().invoices().getFirst());
    }

    private void pay(Long id, SubscriptionInvoiceDtoEx invoice) {
        team.recordPayment(id, invoice.id(), new SubscriptionPaymentVM(SubscriptionPaymentMethod.CASH, invoice.totalAmount(), null));
        em.flush();
    }

    private static AdminDashboardEx.Plan solo(AdminDashboardEx.Revenue revenue) {
        return revenue
            .plans()
            .stream()
            .filter(p -> "Solo".equals(p.nameEn()))
            .findFirst()
            .orElse(new AdminDashboardEx.Plan(AdminDashboardEx.Plan.Kind.PUBLIC, null, null, 0, 0, 0, 0, 0, BigDecimal.ZERO));
    }
}
