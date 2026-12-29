package com.remotiex.clinicos.service.ex;

import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.IntegrationTest;
import com.remotiex.clinicos.domain.*;
import com.remotiex.clinicos.domain.enumeration.*;
import com.remotiex.clinicos.web.rest.ex.vm.AddBookingLineVM;
import com.remotiex.clinicos.web.rest.ex.vm.EditPaymentVM;
import com.remotiex.clinicos.web.rest.ex.vm.RecordPaymentVM;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

/**
 * A clinic with one SERVED visit and nothing paid: an exam at 300 on the bill, and a procedure at 100 on the
 * price list. The doctor gets 60% of an exam and 70% of a procedure. The signed-in user is the owner.
 */
@IntegrationTest
@Transactional
@WithMockUser(AbstractVisitExIT.OWNER)
abstract class AbstractVisitExIT {

    static final String OWNER = "visit-it-owner";

    @Autowired
    PaymentServiceEx payments;

    @Autowired
    CheckoutServiceEx checkout;

    @Autowired
    BillingServiceEx billing;

    @Autowired
    EntityManager em;

    Clinic clinic;
    ClinicMember doctor;
    ShiftInstance shift;
    PatientAccount account;
    PatientProfile profile;
    ServiceItem exam;
    ServiceItem procedure;
    LocalDate today;
    Long clinicId;
    Long bookingId;

    @BeforeEach
    void servedVisit() {
        clinic = save(
            new Clinic()
                .name("Payment IT")
                .slug("payment-it")
                .confirmationMode(ConfirmationMode.AUTO)
                .queuePolicy(QueuePolicy.STRICT_NUMBER)
                .firstVisitFeeScope(FirstVisitFeeScope.NONE)
                .createdAt(Instant.now())
        );
        User user = new User();
        user.setLogin(OWNER);
        user.setPassword("x".repeat(60));
        user.setActivated(true);
        user.setCreatedBy("test");
        save(user);
        save(member(clinic, MemberRole.OWNER, save(new UserProfile().phone("201055500901").fullName("Owner").internalUser(user))));
        doctor = save(member(clinic, MemberRole.DOCTOR, save(new UserProfile().phone("201055500902").fullName("Doctor"))));
        today = LocalDate.now();
        save(
            new CompensationAgreement()
                .clinic(clinic)
                .doctorMember(doctor)
                .model(CompModel.PERCENTAGE)
                .paramsJson("{\"doctor_pct\":60,\"by_kind\":{\"procedure\":70}}")
                .effectiveFrom(today)
        );
        shift = shiftOn(today);
        account = save(new PatientAccount().clinic(clinic).phone("201055500903").isBlocked(false));
        profile = save(new PatientProfile().clinic(clinic).account(account).fullName("Patient"));
        exam = save(new ServiceItem().clinic(clinic).kind(ServiceKind.KASHF).nameAr("كشف").price(new BigDecimal("300")).active(true));
        Booking booking = save(
            new Booking()
                .clinic(clinic)
                .shiftInstance(shift)
                .profile(profile)
                .account(account)
                .state(BookingState.SERVED)
                .source(BookingSource.RECEPTIONIST)
                .isOverbook(false)
        );
        procedure = save(
            new ServiceItem().clinic(clinic).kind(ServiceKind.PROCEDURE).nameAr("إجراء").price(new BigDecimal("100")).active(true)
        );
        save(new BookingLine().clinic(clinic).booking(booking).serviceItem(exam).priceAtTime(new BigDecimal("300")));
        em.flush();
        clinicId = clinic.getId();
        bookingId = booking.getId();
    }

    ShiftInstance shiftOn(LocalDate date) {
        return save(
            new ShiftInstance()
                .clinic(clinic)
                .doctorMember(doctor)
                .date(date)
                .startTime("09:00")
                .endTime("22:00")
                .capacity(10)
                .status(ShiftStatus.OPEN)
                .nextQueueNumber(2)
        );
    }

    void addProcedure() {
        AddBookingLineVM vm = new AddBookingLineVM();
        vm.setServiceItemId(procedure.getId());
        billing.addLine(clinicId, bookingId, vm);
    }

    Long pay(String amount) {
        RecordPaymentVM vm = new RecordPaymentVM();
        vm.setMethod(PaymentMethod.CASH);
        vm.setAmount(new BigDecimal(amount));
        return payments.record(clinicId, bookingId, vm).paymentId();
    }

    void correct(Long paymentId, String amount) {
        EditPaymentVM vm = new EditPaymentVM();
        vm.setAmount(new BigDecimal(amount));
        vm.setReason("test");
        payments.edit(clinicId, paymentId, vm);
    }

    void done() {
        checkout.checkout(clinicId, bookingId);
    }

    void assertLedger(String cash, String debt, String doctor, String clinic) {
        assertThat(balance(LedgerAccountType.CLINIC_CASH)).as("cash").isEqualByComparingTo(cash);
        assertThat(balance(LedgerAccountType.PATIENT_CREDIT)).as("patient debt").isEqualByComparingTo(debt);
        assertThat(balance(LedgerAccountType.DOCTOR_PAYABLE).negate()).as("owed to doctor").isEqualByComparingTo(doctor);
        assertThat(balance(LedgerAccountType.CLINIC_REVENUE).negate()).as("clinic revenue").isEqualByComparingTo(clinic);
    }

    BigDecimal balance(LedgerAccountType type) {
        return em
            .createQuery(
                "select coalesce(sum(e.amount), 0) from LedgerEntry e where e.clinic.id = :clinic and e.account.type = :type",
                BigDecimal.class
            )
            .setParameter("clinic", clinicId)
            .setParameter("type", type)
            .getSingleResult();
    }

    static ClinicMember member(Clinic clinic, MemberRole role, UserProfile profile) {
        return new ClinicMember().clinic(clinic).role(role).status(MemberStatus.ACTIVE).userProfile(profile);
    }

    <T> T save(T entity) {
        em.persist(entity);
        return entity;
    }
}
