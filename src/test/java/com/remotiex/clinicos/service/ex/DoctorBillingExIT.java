package com.remotiex.clinicos.service.ex;

import static com.remotiex.clinicos.service.ex.BillingServiceExIT.assertRefused;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.remotiex.clinicos.domain.AuditLog;
import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.ServiceItem;
import com.remotiex.clinicos.domain.User;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.domain.enumeration.BookingSource;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.ServiceKind;
import com.remotiex.clinicos.service.ex.dto.BillSummaryDtoEx;
import com.remotiex.clinicos.service.ex.dto.BookingDtoEx;
import com.remotiex.clinicos.web.rest.ex.vm.AddBookingLineVM;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

/** What a doctor may change on a bill, and the totals the desk sees on the queue. */
class DoctorBillingExIT extends AbstractVisitExIT {

    @Autowired
    private QueueServiceEx queue;

    @ParameterizedTest
    @EnumSource(value = BookingState.class, names = { "IN_ROOM", "SERVED" })
    void aDoctorAddsAndRemovesServicesOnTheirOwnPatientsVisit(BookingState state) {
        visit().setState(state);
        signIn(doctor);

        BillSummaryDtoEx bill = add(procedure, null);
        assertThat(bill.patientName()).isEqualTo("Patient");
        assertThat(bill.totalDue()).isEqualByComparingTo("400");
        bill = billing.removeLine(clinicId, bookingId, bill.lines().get(1).id());
        assertThat(bill.totalDue()).isEqualByComparingTo("300");

        List<AuditLog> log = em
            .createQuery(
                "select a from AuditLog a where a.clinic.id = :clinic and a.entityName = 'BookingLine' order by a.id",
                AuditLog.class
            )
            .setParameter("clinic", clinicId)
            .getResultList();
        assertThat(log).extracting(AuditLog::getAction).containsExactly("ADD", "REMOVE");
        assertThat(log).allSatisfy(entry -> assertThat(entry.getActorUser().getFullName()).isEqualTo("Doctor"));
    }

    @ParameterizedTest
    @CsvSource({ "CONFIRMED, notcalledin", "CHECKED_IN, notcalledin", "DONE, visitclosed", "NO_SHOW, visitclosed" })
    void aDoctorCannotChangeTheBillBeforeOrAfterTheVisit(BookingState state, String error) {
        visit().setState(state);
        Long line = billing.summary(clinicId, bookingId).lines().get(0).id();
        signIn(doctor);
        assertRefused(error, () -> add(procedure, null));
        assertRefused(error, () -> billing.removeLine(clinicId, bookingId, line));
        assertThat(billing.totalDue(bookingId)).isEqualByComparingTo("300");
    }

    @Test
    void aDoctorCannotChangeAnotherDoctorsBill() {
        Long line = billing.summary(clinicId, bookingId).lines().get(0).id();
        signIn(anotherDoctor());
        assertForbidden(() -> add(procedure, null));
        assertForbidden(() -> billing.removeLine(clinicId, bookingId, line));
        assertThat(billing.totalDue(bookingId)).isEqualByComparingTo("300");
    }

    @Test
    void discountsAndPaymentsStayWithTheDesk() {
        signIn(doctor);
        assertForbidden(() -> add(procedure, "10"));
        assertForbidden(() -> pay("300"));
        assertForbidden(this::done);
        assertThat(add(procedure, "0").totalDue()).isEqualByComparingTo("400");
    }

    @Test
    void aDoctorCannotBillAnotherDoctorsService() {
        ServiceItem theirs = save(
            new ServiceItem()
                .clinic(clinic)
                .doctorMember(anotherDoctor())
                .kind(ServiceKind.PROCEDURE)
                .nameAr("سونار")
                .price(new BigDecimal("500"))
                .active(true)
        );
        em.flush();
        signIn(doctor);
        assertRefused("invalidservice", () -> add(theirs, null));
        procedure.setDoctorMember(doctor);
        assertThat(add(procedure, null).totalDue()).isEqualByComparingTo("400");
    }

    /** 60% of the 300 exam and 70% of the 100 procedure: 250 to the doctor, 150 to the clinic. */
    @Test
    void aServiceTheDoctorAddsAfterAPaymentIsSettledAtItsOwnRate() {
        pay("300");
        Long line = billing.summary(clinicId, bookingId).lines().get(0).id();
        signIn(doctor);
        assertThat(add(procedure, null).balance()).isEqualByComparingTo("100");
        assertRefused("alreadypaid", () -> billing.removeLine(clinicId, bookingId, line));

        signIn(OWNER);
        pay("100");
        done();
        assertLedger("400", "0", "250", "150");
    }

    @Test
    void theQueueShowsWhatEachVisitOwesAndHasPaid() {
        Booking noBill = save(
            new Booking()
                .clinic(clinic)
                .shiftInstance(shift)
                .profile(profile)
                .account(account)
                .state(BookingState.CHECKED_IN)
                .source(BookingSource.RECEPTIONIST)
                .isOverbook(false)
        );
        em.flush();
        add(procedure, "20");
        assertTotals(bookingId, "380", "0");
        Long payment = pay("300");
        assertTotals(bookingId, "380", "300");
        correct(payment, "0");
        assertTotals(bookingId, "380", "0");
        assertTotals(noBill.getId(), "0", "0");
    }

    private void assertTotals(Long visit, String due, String paid) {
        em.flush();
        BookingDtoEx row = queue
            .getQueue(clinicId, shift.getId())
            .stream()
            .filter(b -> b.bookingId().equals(visit))
            .findFirst()
            .orElseThrow();
        assertThat(row.totalDue()).as("due").isEqualByComparingTo(due);
        assertThat(row.totalPaid()).as("paid").isEqualByComparingTo(paid);
    }

    private BillSummaryDtoEx add(ServiceItem service, String discount) {
        AddBookingLineVM vm = new AddBookingLineVM();
        vm.setServiceItemId(service.getId());
        if (discount != null) {
            vm.setDiscount(new BigDecimal(discount));
            vm.setDiscountReason("test");
        }
        return billing.addLine(clinicId, bookingId, vm);
    }

    private Booking visit() {
        return em.find(Booking.class, bookingId);
    }

    private ClinicMember anotherDoctor() {
        return save(member(clinic, MemberRole.DOCTOR, save(new UserProfile().phone("201055500905").fullName("Other doctor"))));
    }

    private void signIn(ClinicMember member) {
        User user = new User();
        user.setLogin("visit-it-" + member.getId());
        user.setPassword("x".repeat(60));
        user.setActivated(true);
        user.setCreatedBy("test");
        save(user);
        member.getUserProfile().setInternalUser(user);
        em.flush();
        signIn(user.getLogin());
    }

    private static void signIn(String login) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(login, "", List.of()));
    }

    private static void assertForbidden(org.assertj.core.api.ThrowableAssert.ThrowingCallable call) {
        assertThatThrownBy(call)
            .isInstanceOf(ResponseStatusException.class)
            .extracting(e -> ((ResponseStatusException) e).getStatusCode().value())
            .isEqualTo(403);
    }
}
