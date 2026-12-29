package com.remotiex.clinicos.service.ex;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import com.remotiex.clinicos.domain.*;
import com.remotiex.clinicos.domain.enumeration.*;
import com.remotiex.clinicos.repository.UserRepository;
import com.remotiex.clinicos.security.AuthoritiesConstants;
import com.remotiex.clinicos.service.ex.dto.*;
import com.remotiex.clinicos.service.ex.dto.AdminAttentionEx.Kind;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.OpenComplaintVM;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.web.server.ResponseStatusException;

/** What the ClinicOS team sees and may change. The fixture's clinic has everything set up but shifts and a policy. */
class AdminConsoleExIT extends AbstractVisitExIT {

    private static final PageRequest FIRST_PAGE = PageRequest.of(0, 20);

    @Autowired
    private AdminClinicListServiceEx clinics;

    @Autowired
    private AdminMonitoringServiceEx monitoring;

    @Autowired
    private AdminSupportServiceEx support;

    @Autowired
    private ComplaintServiceEx complaints;

    @Autowired
    private ClinicClockEx clock;

    @Autowired
    private UserRepository users;

    @Autowired
    private PasswordEncoder encoder;

    @Test
    void aClinicIsReadyOnceEveryStepIsDone() {
        assertThat(row().setup()).isEqualTo(new AdminClinicRowEx.Setup(true, true, false, true, false));
        assertThat(found(AdminClinicFilterEx.SETUP_UNFINISHED)).isTrue();
        assertThat(found(AdminClinicFilterEx.READY)).isFalse();

        finishSetup();
        assertThat(row().setup()).isEqualTo(new AdminClinicRowEx.Setup(true, true, true, true, true));
        assertThat(found(AdminClinicFilterEx.SETUP_UNFINISHED)).isFalse();
        assertThat(found(AdminClinicFilterEx.READY)).isTrue();
    }

    @Test
    void everyActiveDoctorNeedsAPayAgreement() {
        ClinicMember second = save(member(clinic, MemberRole.DOCTOR, save(new UserProfile().phone("201055500905").fullName("Second"))));
        em.flush();
        assertThat(row().setup().pay()).isFalse();
        second.setStatus(MemberStatus.DEACTIVATED);
        em.flush();
        assertThat(row().setup().pay()).isTrue();
    }

    @Test
    void theOwnerIsShownAndFoundByNameAndPhone() {
        assertThat(row())
            .extracting(AdminClinicRowEx::ownerFullName, AdminClinicRowEx::ownerPhone)
            .containsExactly("Owner", "201055500901");
        assertThat(clinics.list("01055500901", AdminClinicFilterEx.ALL, FIRST_PAGE))
            .extracting(AdminClinicRowEx::clinicId)
            .contains(clinicId);
    }

    @Test
    void aReadyClinicWithoutRecentActivityIsIdle() {
        finishSetup();
        assertThat(found(AdminClinicFilterEx.IDLE)).as("just created").isFalse();

        Instant longAgo = Instant.now().minus(Duration.ofDays(30));
        clinic.setCreatedAt(longAgo);
        event(longAgo);
        assertThat(found(AdminClinicFilterEx.IDLE)).isTrue();
        assertThat(attention()).containsExactly(tuple(Kind.IDLE, 1L, LocalDate.ofInstant(longAgo, clock.zone())));

        event(Instant.now());
        assertThat(found(AdminClinicFilterEx.IDLE)).isFalse();
        assertThat(attention()).isEmpty();
        assertThat(row().lastActivityAt()).isAfter(Instant.now().minusSeconds(60));
    }

    @Test
    void openComplaintsAndCashDifferencesNeedAttention() {
        pay("300");
        em.flush();
        Receipt receipt = em
            .createQuery("from Receipt where clinic.id = :id", Receipt.class)
            .setParameter("id", clinicId)
            .getSingleResult();
        OpenComplaintVM vm = new OpenComplaintVM();
        vm.setClaimedAmount(new BigDecimal("200"));
        complaints.openFromReceipt(receipt.getPublicToken(), vm);
        close(clock.today(), "-50");
        close(clock.today().minusDays(1), "0");
        close(clock.today().minusDays(8), "20");
        em.flush();

        assertThat(attention()).containsExactly(
            tuple(Kind.OPEN_COMPLAINTS, 1L, clock.today()),
            tuple(Kind.CASH_DIFFERENCE, 1L, clock.today()),
            tuple(Kind.SETUP_UNFINISHED, 1L, clock.today())
        );
    }

    @Test
    void activityCountsEachPaymentOnceEvenWhenCorrected() {
        shift.setDate(clock.today());
        Long payment = pay("300");
        correct(payment, "250");
        close(clock.today(), "-50");
        em.flush();

        List<AdminActivityDayEx> days = monitoring.activity(clinicId, 7);
        assertThat(days).hasSize(7);
        assertThat(days.getFirst())
            .extracting(
                AdminActivityDayEx::date,
                AdminActivityDayEx::bookings,
                AdminActivityDayEx::visits,
                AdminActivityDayEx::noShows,
                AdminActivityDayEx::payments
            )
            .containsExactly(clock.today(), 1L, 0L, 0L, 1L);
        assertThat(days.getFirst().cashDifference()).isEqualByComparingTo("-50");
        assertThat(days.getLast()).isEqualTo(new AdminActivityDayEx(clock.today().minusDays(6), 0, 0, 0, 0, null));
    }

    @Test
    void refusesUnknownClinicsAndLongPeriods() {
        assertThatThrownBy(() -> monitoring.activity(-1L, 7)).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> monitoring.audit(-1L, FIRST_PAGE)).isInstanceOf(ResponseStatusException.class);
        assertRefused("invalidrange", () -> monitoring.activity(clinicId, 93));
        assertRefused("invalidrange", () -> monitoring.messages(0));
    }

    @Test
    void messagesAreCountedByStatus() {
        pay("100");
        pay("200");
        em.flush();
        assertThat(monitoring.messages(1))
            .filteredOn(c -> c.clinicId().equals(clinicId))
            .containsExactly(new AdminMessageCountsEx(clinicId, "Payment IT", 2, 0, 0, 0));
    }

    /** A clinic's reasons are free text and can name a patient. */
    @Test
    void theAuditLogHidesWhatTheClinicTyped() {
        correct(pay("300"), "250");
        em.flush();
        assertThat(monitoring.audit(clinicId, FIRST_PAGE))
            .extracting(AdminAuditEntryEx::action, AdminAuditEntryEx::actor, AdminAuditEntryEx::byTeam, AdminAuditEntryEx::reason)
            .containsExactly(tuple("EDIT", "Owner", false, null), tuple("RECORD", "Owner", false, null));
    }

    @Test
    @WithMockUser("ops.one")
    void aPasswordResetReplacesThePasswordAndIsAudited() {
        User user = doctorAccount(AuthoritiesConstants.USER);
        TemporaryPasswordEx reset = support.resetPassword(clinicId, doctor.getId(), "forgot; called back");
        assertThat(reset.phone()).isEqualTo("201055500902");
        assertThat(encoder.matches(reset.temporaryPassword(), user.getPassword())).isTrue();
        em.flush();
        assertThat(monitoring.audit(clinicId, FIRST_PAGE))
            .extracting(AdminAuditEntryEx::action, AdminAuditEntryEx::actor, AdminAuditEntryEx::byTeam, AdminAuditEntryEx::reason)
            .containsExactly(tuple("PASSWORD_RESET", "ops.one", true, "forgot; called back"));
        assertThat(
            em
                .createQuery("select count(a) from AuditLog a where a.afterJson like :p", Long.class)
                .setParameter("p", "%" + reset.temporaryPassword() + "%")
                .getSingleResult()
        ).isZero();
    }

    @Test
    @WithMockUser("ops.one")
    void aTeamAccountCannotBeTakenOverThroughItsClinic() {
        User user = doctorAccount(AuthoritiesConstants.ADMIN);
        String before = user.getPassword();
        assertRefused("teamaccount", () -> support.resetPassword(clinicId, doctor.getId(), "x"));
        assertThat(user.getPassword()).isEqualTo(before);
    }

    @Test
    @WithMockUser("ops.one")
    void aMemberCanBeDeactivatedAndBack() {
        support.setStatus(clinicId, doctor.getId(), MemberStatus.DEACTIVATED, "left the clinic");
        support.setStatus(clinicId, doctor.getId(), MemberStatus.DEACTIVATED, "again");
        support.setStatus(clinicId, doctor.getId(), MemberStatus.ACTIVE, "came back");
        em.flush();
        assertThat(doctor.getStatus()).isEqualTo(MemberStatus.ACTIVE);
        assertThat(monitoring.audit(clinicId, FIRST_PAGE))
            .extracting(AdminAuditEntryEx::action, AdminAuditEntryEx::reason)
            .containsExactly(tuple("ACTIVATE", "came back"), tuple("DEACTIVATE", "left the clinic"));
    }

    @Test
    void theOwnerAndOtherClinicsMembersCannotBeChanged() {
        Long ownerId = em
            .createQuery("select m.id from ClinicMember m where m.clinic.id = :id and m.role = :role", Long.class)
            .setParameter("id", clinicId)
            .setParameter("role", MemberRole.OWNER)
            .getSingleResult();
        assertRefused("cannotchangeowner", () -> support.setStatus(clinicId, ownerId, MemberStatus.DEACTIVATED, "x"));
        assertThatThrownBy(() -> support.resetPassword(clinicId + 1, doctor.getId(), "x")).isInstanceOf(ResponseStatusException.class);
    }

    private void finishSetup() {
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
        save(new ClinicPolicy().clinic(clinic).version(1).contentJson("{}").active(true));
        em.flush();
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
        em.flush();
    }

    private void close(LocalDate date, String difference) {
        BigDecimal discrepancy = new BigDecimal(difference);
        save(
            new DayClose()
                .clinic(clinic)
                .date(date)
                .expectedCash(new BigDecimal("300"))
                .countedCash(new BigDecimal("300").add(discrepancy))
                .discrepancy(discrepancy)
        );
    }

    private User doctorAccount(String authority) {
        User user = new User();
        user.setLogin("201055500902");
        user.setPassword(encoder.encode("before"));
        user.setActivated(true);
        user.setCreatedBy("test");
        user.setAuthorities(new HashSet<>(Set.of(em.find(Authority.class, authority))));
        users.save(user);
        doctor.getUserProfile().setInternalUser(user);
        em.flush();
        return user;
    }

    private AdminClinicRowEx row() {
        return clinics.row(clinic);
    }

    private boolean found(AdminClinicFilterEx filter) {
        return clinics
            .list("payment-it", filter, FIRST_PAGE)
            .stream()
            .anyMatch(r -> r.clinicId().equals(clinicId));
    }

    private List<org.assertj.core.groups.Tuple> attention() {
        return monitoring
            .attention()
            .stream()
            .filter(i -> i.clinicId().equals(clinicId))
            .map(i -> tuple(i.kind(), i.count(), i.since()))
            .toList();
    }

    private static void assertRefused(String key, org.assertj.core.api.ThrowableAssert.ThrowingCallable call) {
        assertThatThrownBy(call).isInstanceOfSatisfying(BadRequestAlertException.class, e -> assertThat(e.getErrorKey()).isEqualTo(key));
    }
}
