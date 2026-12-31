package com.remotiex.clinicos.service.ex;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.remotiex.clinicos.domain.*;
import com.remotiex.clinicos.domain.enumeration.*;
import com.remotiex.clinicos.service.ex.dto.AdminNoticeDtoEx;
import com.remotiex.clinicos.service.ex.dto.NoticeDtoEx;
import com.remotiex.clinicos.service.ex.dto.NoticesDtoEx.Billing;
import com.remotiex.clinicos.service.ex.dto.NoticesDtoEx.BillingReason;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.PublishNoticeVM;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.server.ResponseStatusException;

class NoticeServiceExIT extends AbstractVisitExIT {

    @Autowired
    private NoticeServiceEx notices;

    @Autowired
    private AdminNoticeServiceEx team;

    @Autowired
    private ClinicClockEx clock;

    @BeforeEach
    void joinedYesterday() {
        clinic.setCreatedAt(Instant.now().minus(1, ChronoUnit.DAYS));
        em.flush();
    }

    @Test
    void anOwnerSeesNewestFirstUntilRead() {
        publish("First", NoticeAudience.EVERYONE, null);
        publish("Second", NoticeAudience.OWNERS, clock.today());
        assertThat(shown()).containsExactly("Second", "First");

        Long second = notices.list(clinicId).notices().getFirst().id();
        notices.markRead(clinicId, second);
        notices.markRead(clinicId, second);
        em.clear();
        assertThat(notices.list(clinicId).notices()).extracting(NoticeDtoEx::read).containsExactly(true, false);
        assertThat(team.list())
            .filteredOn(n -> n.id().equals(second))
            .extracting(AdminNoticeDtoEx::readers)
            .containsExactly(1L);
    }

    @Test
    void othersSeeOnlyWhatIsForEveryoneAndNoBilling() {
        subscription(SubscriptionStatus.PAST_DUE, 0, false);
        publish("Owners", NoticeAudience.OWNERS, null);
        publish("Everyone", NoticeAudience.EVERYONE, null);
        Long forOwners = notices.list(clinicId).notices().getLast().id();
        em.createQuery("update ClinicMember m set m.role = :role where m.clinic.id = :id and m.userProfile.fullName = 'Owner'")
            .setParameter("role", MemberRole.RECEPTIONIST)
            .setParameter("id", clinicId)
            .executeUpdate();
        em.clear();

        assertThat(shown()).containsExactly("Everyone");
        assertThat(notices.list(clinicId).billing()).isNull();
        assertThatThrownBy(() -> notices.markRead(clinicId, forOwners))
            .isInstanceOf(ResponseStatusException.class)
            .hasMessageContaining("404");
    }

    @Test
    void aWithdrawnEndedOrOlderNoticeIsGone() {
        publish("Withdrawn", NoticeAudience.EVERYONE, null);
        Long withdrawn = team.list().getFirst().id();
        team.withdraw(withdrawn);
        publish("Ended", NoticeAudience.EVERYONE, clock.today());
        em.createQuery("update Notice n set n.lastDay = :day where n.titleEn = 'Ended'")
            .setParameter("day", clock.today().minusDays(1))
            .executeUpdate();
        publish("Before the clinic joined", NoticeAudience.EVERYONE, null);
        em.createQuery("update Notice n set n.publishedAt = :at where n.titleEn like 'Before%'")
            .setParameter("at", Instant.now().minus(2, ChronoUnit.DAYS))
            .executeUpdate();
        em.clear();

        assertThat(shown()).isEmpty();
        assertThat(team.list().subList(0, 3))
            .extracting(AdminNoticeDtoEx::state)
            .containsExactly(AdminNoticeDtoEx.State.SHOWN, AdminNoticeDtoEx.State.ENDED, AdminNoticeDtoEx.State.WITHDRAWN);
        assertThatThrownBy(() -> notices.markRead(clinicId, withdrawn)).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void publishingIsAuditedAndNeedsADayAhead() {
        publish("Audited", NoticeAudience.EVERYONE, null);
        em.flush();
        assertThat(
            em.createQuery("select l.action from AuditLog l where l.entityName = 'Notice' order by l.id desc", String.class).getResultList()
        ).startsWith("PUBLISH");
        assertThatThrownBy(() -> publish("Late", NoticeAudience.EVERYONE, clock.today().minusDays(1))).isInstanceOf(
            BadRequestAlertException.class
        );
    }

    @ParameterizedTest
    @CsvSource({
        "TRIALING, 8, false, ",
        "TRIALING, 7, false, TRIAL_ENDING",
        "TRIALING, 7, true, ENDING",
        "ACTIVE, 7, false, PAYMENT_DUE",
        "ACTIVE, 8, true, ",
        "COMPED, 1, false, PAYMENT_DUE",
        "PAST_DUE, 0, false, UNPAID",
        "READ_ONLY, -7, false, UNPAID",
        "READ_ONLY, 0, true, ENDED",
    })
    void theOwnerIsToldWhatIsDue(SubscriptionStatus status, int daysLeft, boolean cancelled, BillingReason expected) {
        subscription(status, daysLeft, cancelled);
        LocalDate end = clock.today().plusDays(daysLeft);
        assertThat(notices.list(clinicId).billing()).isEqualTo(expected != null ? new Billing(expected, end) : null);
    }

    @ParameterizedTest
    @CsvSource({ "TRIALING, 8, ", "TRIALING, 7, CHOOSE_PACKAGE", "PAST_DUE, 0, NO_PACKAGE", "READ_ONLY, -7, NO_PACKAGE" })
    void withoutAPackageTheOwnerIsAskedToChoose(SubscriptionStatus status, int daysLeft, BillingReason expected) {
        subscription(status, daysLeft, false).planVersion(null).agreedPrice(null);
        em.flush();
        LocalDate end = clock.today().plusDays(daysLeft);
        assertThat(notices.list(clinicId).billing()).isEqualTo(expected != null ? new Billing(expected, end) : null);
    }

    @Test
    void aComingVersionIsAnnouncedWithItsDay() {
        LocalDate from = clock.today().plusDays(40);
        subscription(SubscriptionStatus.ACTIVE, 10, false).nextVersion(packageOnSale("CLINIC")).nextPlanFrom(from);
        em.flush();
        assertThat(notices.list(clinicId).billing()).isEqualTo(new Billing(BillingReason.PACKAGE_CHANGES, from));
    }

    @Test
    void aDeclinedCardIsNamedAsTheCause() {
        ClinicSubscription subscription = subscription(SubscriptionStatus.PAST_DUE, -1, false);
        save(
            new PaymobAttempt()
                .subscription(subscription)
                .purpose(PaymobPurpose.CARD_CHARGE)
                .status(PaymobStatus.DECLINED)
                .amount(BigDecimal.TEN)
                .reference("notice-it")
                .needsRefund(false)
                .startedAt(Instant.now())
        );
        em.flush();
        assertThat(notices.list(clinicId).billing().reason()).isEqualTo(BillingReason.CARD_DECLINED);
    }

    private java.util.List<String> shown() {
        return notices.list(clinicId).notices().stream().map(NoticeDtoEx::titleEn).toList();
    }

    private void publish(String title, NoticeAudience audience, LocalDate lastDay) {
        team.publish(new PublishNoticeVM(NoticeKind.INFO, audience, "عنوان", title, "نص", "Body", lastDay));
    }

    private ClinicSubscription subscription(SubscriptionStatus status, int daysLeft, boolean cancelled) {
        SubscriptionPlanVersion plan = packageOnSale("SOLO");
        LocalDate end = clock.today().plusDays(daysLeft);
        ClinicSubscription subscription = save(
            new ClinicSubscription()
                .annualRevenue(BigDecimal.ZERO)
                .clinic(clinic)
                .planVersion(plan)
                .graceDays(7)
                .status(status)
                .agreedPrice(plan.getPrice())
                .coveredUntil(end)
                .billingDay(end.getDayOfMonth())
                .cancelAtPeriodEnd(cancelled)
        );
        em.flush();
        return subscription;
    }
}
