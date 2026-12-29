package com.remotiex.clinicos.service.ex;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import com.remotiex.clinicos.domain.AuditLog;
import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.BookingLine;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.PatientAccount;
import com.remotiex.clinicos.domain.Receipt;
import com.remotiex.clinicos.domain.ServiceItem;
import com.remotiex.clinicos.domain.enumeration.BookingSource;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import com.remotiex.clinicos.domain.enumeration.CompModel;
import com.remotiex.clinicos.domain.enumeration.MessageStatus;
import com.remotiex.clinicos.domain.enumeration.ServiceKind;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.AddBookingLineVM;
import com.remotiex.clinicos.web.rest.ex.vm.CompensationVM;
import com.remotiex.clinicos.web.rest.ex.vm.CreateBookingVM;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.server.ResponseStatusException;

/** What may change a bill, what is refused, and what is written to the audit log. */
class BillingServiceExIT extends AbstractVisitExIT {

    @Autowired
    private BookingServiceEx bookings;

    @Autowired
    private PatientServiceEx patients;

    @Autowired
    private CompensationServiceEx compensation;

    @Test
    void aPaidVisitsLineCannotBeRemovedThroughAnotherVisit() {
        pay("300");
        Long paidLine = lines(bookingId).get(0).getId();
        Long unpaidVisit = visit(BookingState.SERVED, exam).getId();

        assertThatThrownBy(() -> billing.removeLine(clinicId, unpaidVisit, paidLine)).isInstanceOf(ResponseStatusException.class);
        assertThat(lines(bookingId)).hasSize(1);
    }

    @Test
    void aClosedVisitsLineCannotBeRemoved() {
        done();
        Long line = lines(bookingId).get(0).getId();
        assertRefused("visitclosed", () -> billing.removeLine(clinicId, bookingId, line));
        assertThat(lines(bookingId)).hasSize(1);
    }

    @Test
    void addingAndRemovingAServiceIsAudited() {
        add("20", "loyal patient");
        Long line = lines(bookingId).get(1).getId();
        billing.removeLine(clinicId, bookingId, line);

        List<AuditLog> log = audit("BookingLine");
        assertThat(log).extracting(AuditLog::getAction).containsExactly("ADD", "REMOVE");
        assertThat(log).allSatisfy(entry -> {
            assertThat(entry.getActorUser().getFullName()).isEqualTo("Owner");
            assertThat(entry.getEntityId()).isEqualTo(String.valueOf(line));
        });
        assertThat(log.get(0).getBeforeJson()).isNull();
        assertThat(log.get(0).getAfterJson()).contains("booking=" + bookingId, "price=100", "discount=20", "reason=loyal patient");
        assertThat(log.get(1).getBeforeJson()).isEqualTo(log.get(0).getAfterJson());
        assertThat(log.get(1).getAfterJson()).isNull();
    }

    @ParameterizedTest
    @CsvSource(
        value = { "20,NULL,discountreasonrequired", "20,' ',discountreasonrequired", "100.01,why,discounttoohigh" },
        nullValues = "NULL"
    )
    void aDiscountNeedsAReasonAndStaysWithinThePrice(String discount, String reason, String error) {
        assertRefused(error, () -> add(discount, reason));
        assertThat(lines(bookingId)).hasSize(1);
    }

    @Test
    void aFullDiscountIsAllowed() {
        add("100", "free");
        assertThat(billing.totalDue(bookingId)).isEqualByComparingTo("300");
    }

    @Test
    void aReceiptIsNotMarkedDeliveredUntilItIsSent() {
        Long paymentId = pay("300");
        Receipt receipt = em
            .createQuery("select r from Receipt r where r.payment.id = :id", Receipt.class)
            .setParameter("id", paymentId)
            .getSingleResult();
        assertThat(receipt.getDeliveredAt()).isNull();
        assertThat(payments.toDto(receipt.getPayment()).receiptStatus()).isEqualTo(MessageStatus.QUEUED);
    }

    /** Window 14 days; the normal price is 200 and the follow-up price 50. */
    @ParameterizedTest
    @CsvSource({ "14, DONE, KASHF, 50", "15, DONE, KASHF, 200", "3, CANCELLED_PATIENT, KASHF, 200", "3, DONE, PROCEDURE, 200" })
    void aFollowUpUsesItsPriceOnlyInsideTheWindow(int daysAgo, BookingState state, ServiceKind kind, String price) {
        Booking earlier = visit(state, kind == ServiceKind.KASHF ? exam : procedure);
        earlier.setShiftInstance(shiftOn(today.minusDays(daysAgo)));
        assertThat(bookedPrice(followUp(14, "50"), earlier.getId())).isEqualByComparingTo(price);
    }

    @Test
    void aFollowUpWithoutAnEarlierVisitOrAFollowUpPriceUsesTheNormalPrice() {
        assertThat(bookedPrice(followUp(14, "50"), null)).isEqualByComparingTo("200");
        Booking earlier = visit(BookingState.DONE, exam);
        assertThat(bookedPrice(followUp(14, null), earlier.getId())).isEqualByComparingTo("200");
    }

    @Test
    void aFollowUpWithoutAWindowHasNoTimeLimit() {
        Booking earlier = visit(BookingState.DONE, exam);
        earlier.setShiftInstance(shiftOn(today.minusDays(400)));
        assertThat(bookedPrice(followUp(null, "0"), earlier.getId())).isEqualByComparingTo("0");
    }

    @Test
    void aBlockedPatientCannotBookUntilUnblocked() {
        patients.block(clinicId, account.getId(), "three no-shows");
        assertRefused("patientblocked", () -> bookedPrice(exam, null));

        patients.unblock(clinicId, account.getId());
        assertThat(bookedPrice(exam, null)).isEqualByComparingTo("300");
        assertThat(audit("PatientAccount"))
            .extracting(AuditLog::getAction, AuditLog::getBeforeJson, AuditLog::getAfterJson)
            .containsExactly(
                tuple("BLOCK", "not blocked", "blocked; reason=three no-shows"),
                tuple("UNBLOCK", "blocked; reason=three no-shows", "not blocked")
            );
    }

    @Test
    void anotherClinicsPatientCannotBeBlocked() {
        Clinic other = save(
            new Clinic()
                .name("Other")
                .slug("billing-it-other")
                .confirmationMode(clinic.getConfirmationMode())
                .queuePolicy(clinic.getQueuePolicy())
                .firstVisitFeeScope(clinic.getFirstVisitFeeScope())
                .createdAt(clinic.getCreatedAt())
        );
        PatientAccount theirs = save(new PatientAccount().clinic(other).phone("201055500904").isBlocked(false));
        em.flush();
        assertThatThrownBy(() -> patients.block(clinicId, theirs.getId(), "x")).isInstanceOf(ResponseStatusException.class);
        assertThat(theirs.getIsBlocked()).isFalse();
    }

    @ParameterizedTest
    @EnumSource(value = CompModel.class, names = { "SALARY", "HYBRID" })
    void aDoctorCannotBePutOnAPayModelThatPaymentsReject(CompModel model) {
        CompensationVM vm = new CompensationVM();
        vm.setModel(model);
        vm.setParamsJson("{}");
        vm.setEffectiveFrom(today);
        assertRefused("unsupportedcompmodel", () -> compensation.create(clinicId, doctor.getId(), vm));
    }

    private void add(String discount, String reason) {
        AddBookingLineVM vm = new AddBookingLineVM();
        vm.setServiceItemId(procedure.getId());
        vm.setDiscount(new BigDecimal(discount));
        vm.setDiscountReason(reason);
        billing.addLine(clinicId, bookingId, vm);
    }

    private ServiceItem followUp(Integer windowDays, String followupPrice) {
        return save(
            new ServiceItem()
                .clinic(clinic)
                .kind(ServiceKind.ESTESHARA)
                .nameAr("استشارة")
                .price(new BigDecimal("200"))
                .followupWindowDays(windowDays)
                .followupPrice(followupPrice == null ? null : new BigDecimal(followupPrice))
                .active(true)
        );
    }

    /** Books the service for today and returns the price put on the bill. */
    private BigDecimal bookedPrice(ServiceItem service, Long parentBookingId) {
        em.flush();
        CreateBookingVM vm = new CreateBookingVM();
        vm.setShiftInstanceId(shift.getId());
        vm.setProfileId(profile.getId());
        vm.setVisitTypeServiceId(service.getId());
        vm.setParentBookingId(parentBookingId);
        vm.setAllowDuplicate(true);
        return lines(bookings.create(clinicId, vm).bookingId()).get(0).getPriceAtTime();
    }

    private Booking visit(BookingState state, ServiceItem service) {
        Booking visit = save(
            new Booking()
                .clinic(clinic)
                .shiftInstance(shift)
                .profile(profile)
                .account(account)
                .visitTypeService(service)
                .state(state)
                .source(BookingSource.RECEPTIONIST)
                .isOverbook(false)
        );
        em.flush();
        return visit;
    }

    private List<BookingLine> lines(Long visitId) {
        return em
            .createQuery("select l from BookingLine l where l.booking.id = :id order by l.id", BookingLine.class)
            .setParameter("id", visitId)
            .getResultList();
    }

    private List<AuditLog> audit(String entityName) {
        return em
            .createQuery("select a from AuditLog a where a.clinic.id = :clinic and a.entityName = :name order by a.id", AuditLog.class)
            .setParameter("clinic", clinicId)
            .setParameter("name", entityName)
            .getResultList();
    }

    static void assertRefused(String errorKey, org.assertj.core.api.ThrowableAssert.ThrowingCallable call) {
        assertThatThrownBy(call)
            .isInstanceOf(BadRequestAlertException.class)
            .extracting(e -> ((BadRequestAlertException) e).getErrorKey())
            .isEqualTo(errorKey);
    }
}
