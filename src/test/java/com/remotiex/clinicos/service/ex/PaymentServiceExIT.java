package com.remotiex.clinicos.service.ex;

import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.IntegrationTest;
import com.remotiex.clinicos.domain.*;
import com.remotiex.clinicos.domain.enumeration.*;
import com.remotiex.clinicos.web.rest.ex.vm.EditPaymentVM;
import com.remotiex.clinicos.web.rest.ex.vm.RecordPaymentVM;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

/**
 * Money taken or corrected AFTER a visit is DONE. Checkout has already split the unpaid part with the
 * doctor, so collecting it must clear the patient's debt and never split the same money again.
 *
 * <p>One visit: 300 due, doctor on 60% (180), clinic 40% (120).
 */
@IntegrationTest
@Transactional
@WithMockUser(PaymentServiceExIT.OWNER)
class PaymentServiceExIT {

    static final String OWNER = "payment-it-owner";

    @Autowired
    private PaymentServiceEx payments;

    @Autowired
    private CheckoutServiceEx checkout;

    @Autowired
    private EntityManager em;

    private Long clinicId;
    private Long bookingId;

    @BeforeEach
    void servedVisit() {
        Clinic clinic = save(
            new Clinic()
                .name("Payment IT")
                .slug("payment-it")
                .confirmationMode(ConfirmationMode.AUTO)
                .queuePolicy(QueuePolicy.STRICT_NUMBER)
                .firstVisitFeeScope(FirstVisitFeeScope.NONE)
        );
        User user = new User();
        user.setLogin(OWNER);
        user.setPassword("x".repeat(60));
        user.setActivated(true);
        user.setCreatedBy("test");
        save(user);
        save(member(clinic, MemberRole.OWNER, save(new UserProfile().phone("201055500901").fullName("Owner").internalUser(user))));
        ClinicMember doctor = save(member(clinic, MemberRole.DOCTOR, save(new UserProfile().phone("201055500902").fullName("Doctor"))));
        LocalDate today = LocalDate.now();
        save(
            new CompensationAgreement()
                .clinic(clinic)
                .doctorMember(doctor)
                .model(CompModel.PERCENTAGE)
                .paramsJson("{\"doctor_pct\":60}")
                .effectiveFrom(today)
        );
        ShiftInstance shift = save(
            new ShiftInstance()
                .clinic(clinic)
                .doctorMember(doctor)
                .date(today)
                .startTime("09:00")
                .endTime("22:00")
                .capacity(10)
                .status(ShiftStatus.OPEN)
                .nextQueueNumber(2)
        );
        PatientAccount account = save(new PatientAccount().clinic(clinic).phone("201055500903").isBlocked(false));
        PatientProfile profile = save(new PatientProfile().clinic(clinic).account(account).fullName("Patient"));
        ServiceItem exam = save(
            new ServiceItem().clinic(clinic).kind(ServiceKind.KASHF).nameAr("كشف").price(new BigDecimal("300")).active(true)
        );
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
        save(new BookingLine().clinic(clinic).booking(booking).serviceItem(exam).priceAtTime(new BigDecimal("300")));
        em.flush();
        clinicId = clinic.getId();
        bookingId = booking.getId();
    }

    @Test
    void paidInFullBeforeDone() {
        pay("300");
        done();
        assertLedger("300", "0", "180", "120");
    }

    @Test
    void latePaymentClearsTheDebtWithoutPayingTheDoctorTwice() {
        done();
        assertLedger("0", "300", "180", "120");
        pay("300");
        assertLedger("300", "0", "180", "120");
    }

    @Test
    void latePartialPaymentsReduceTheDebt() {
        done();
        pay("100");
        assertLedger("100", "200", "180", "120");
        pay("200");
        assertLedger("300", "0", "180", "120");
    }

    @Test
    void correctingUpwardsAfterDoneClearsTheDebt() {
        Long paymentId = pay("280");
        done();
        assertLedger("280", "20", "180", "120");
        correct(paymentId, "300");
        assertLedger("300", "0", "180", "120");
    }

    @Test
    void correctingOrVoidingALatePaymentRestoresTheDebt() {
        done();
        Long paymentId = pay("300");
        correct(paymentId, "100");
        assertLedger("100", "200", "180", "120");
        correct(paymentId, "0");
        assertLedger("0", "300", "180", "120");
    }

    @Test
    void correctingDownwardsKeepsTheDebtUntilTheRestIsPaid() {
        Long paymentId = pay("280");
        done();
        correct(paymentId, "100");
        // The 180 taken off the payment is no longer split; the 20 booked at checkout is still owed.
        assertLedger("100", "20", "72", "48");
        pay("200");
        assertLedger("300", "0", "180", "120");
    }

    private Long pay(String amount) {
        RecordPaymentVM vm = new RecordPaymentVM();
        vm.setMethod(PaymentMethod.CASH);
        vm.setAmount(new BigDecimal(amount));
        return payments.record(clinicId, bookingId, vm).paymentId();
    }

    private void correct(Long paymentId, String amount) {
        EditPaymentVM vm = new EditPaymentVM();
        vm.setAmount(new BigDecimal(amount));
        vm.setReason("test");
        payments.edit(clinicId, paymentId, vm);
    }

    private void done() {
        checkout.checkout(clinicId, bookingId);
    }

    private void assertLedger(String cash, String debt, String doctor, String clinic) {
        assertThat(balance(LedgerAccountType.CLINIC_CASH)).as("cash").isEqualByComparingTo(cash);
        assertThat(balance(LedgerAccountType.PATIENT_CREDIT)).as("patient debt").isEqualByComparingTo(debt);
        assertThat(balance(LedgerAccountType.DOCTOR_PAYABLE).negate()).as("owed to doctor").isEqualByComparingTo(doctor);
        assertThat(balance(LedgerAccountType.CLINIC_REVENUE).negate()).as("clinic revenue").isEqualByComparingTo(clinic);
    }

    private BigDecimal balance(LedgerAccountType type) {
        return em
            .createQuery(
                "select coalesce(sum(e.amount), 0) from LedgerEntry e where e.clinic.id = :clinic and e.account.type = :type",
                BigDecimal.class
            )
            .setParameter("clinic", clinicId)
            .setParameter("type", type)
            .getSingleResult();
    }

    private static ClinicMember member(Clinic clinic, MemberRole role, UserProfile profile) {
        return new ClinicMember().clinic(clinic).role(role).status(MemberStatus.ACTIVE).userProfile(profile);
    }

    private <T> T save(T entity) {
        em.persist(entity);
        return entity;
    }
}
