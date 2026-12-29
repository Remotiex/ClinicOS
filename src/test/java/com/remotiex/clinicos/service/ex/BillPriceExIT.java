package com.remotiex.clinicos.service.ex;

import static com.remotiex.clinicos.service.ex.BillingServiceExIT.assertRefused;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.remotiex.clinicos.domain.AuditLog;
import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.Receipt;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import com.remotiex.clinicos.service.ex.dto.BillSummaryDtoEx;
import com.remotiex.clinicos.web.rest.ex.vm.AddBookingLineVM;
import com.remotiex.clinicos.web.rest.ex.vm.LinePriceVM;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

/** Charging another price than the list's, and billing something that was forgotten after the visit was closed. */
class BillPriceExIT extends AbstractVisitExIT {

    private Long line() {
        return billing.summary(clinicId, bookingId).lines().getFirst().id();
    }

    private BillSummaryDtoEx price(Long line, String price) {
        return billing.setPrice(clinicId, bookingId, line, new LinePriceVM(new BigDecimal(price), " long case "));
    }

    /** 500 instead of 300: the doctor's 60% is 300. */
    @Test
    void aDoctorChargesMoreAndTheReceiptShowsBothPrices() {
        Long line = line();
        signIn(doctor);
        BillSummaryDtoEx bill = price(line, "500");
        assertThat(bill.totalDue()).isEqualByComparingTo("500");
        assertThat(bill.lines().getFirst().listPrice()).isEqualByComparingTo("300");
        assertThat(bill.lines().getFirst().priceReason()).isEqualTo("long case");
        assertThat(price(line, "450").lines().getFirst().listPrice()).as("still the list's price").isEqualByComparingTo("300");
        price(line, "500");

        signIn(OWNER);
        pay("500");
        assertLedger("500", "0", "300", "200");
        String receipt = em
            .createQuery("select r from Receipt r where r.clinic.id = :clinic", Receipt.class)
            .setParameter("clinic", clinicId)
            .getSingleResult()
            .getLinesJson();
        assertThat(receipt).contains("\"listPrice\":300");
        assertThat(auditOf("BookingLine"))
            .extracting(AuditLog::getAction, AuditLog::getAfterJson)
            .last()
            .extracting(t -> t.toList().get(1).toString())
            .asString()
            .contains("price=500", "list=300", "why=long case");
    }

    @Test
    void theListPriceAgainNeedsNoExplanation() {
        price(line(), "500");
        BillSummaryDtoEx bill = price(line(), "300");
        assertThat(bill.lines().getFirst().listPrice()).isNull();
        assertThat(bill.lines().getFirst().priceReason()).isNull();
    }

    @Test
    void theDeskOnlyGivesDiscounts() {
        Long line = line();
        signIn(receptionist());
        assertForbidden(() -> price(line, "500"));
        signIn(anotherDoctor());
        assertForbidden(() -> price(line, "500"));
    }

    @Test
    void thePriceIsFixedOnceSomethingIsPaid() {
        pay("100");
        assertRefused("alreadypaid", () -> price(line(), "500"));
    }

    /** Paid 300 and closed; then a 100 procedure at 70%. The patient owes 100, and paying it clears the debt. */
    @Test
    void aForgottenServiceIsOwedByThePatientAndSettledAtItsOwnRate() {
        pay("300");
        done();
        signIn(receptionist());
        BillSummaryDtoEx bill = addLate(UUID.randomUUID());
        assertThat(bill.balance()).isEqualByComparingTo("100");
        assertLedger("300", "100", "250", "150");
        assertThat(em.find(Booking.class, bookingId).getState()).isEqualTo(BookingState.DONE);
        assertThat(auditOf("BookingLine")).extracting(AuditLog::getAction).containsExactly("ADD_AFTER_DONE");

        pay("100");
        assertLedger("400", "0", "250", "150");
    }

    /** 350 was paid for a 300 bill, so 50 of the new 100 is already in the ledger. */
    @Test
    void anOverpaymentCountsTowardsTheForgottenService() {
        pay("350");
        done();
        assertThat(addLate(UUID.randomUUID()).balance()).isEqualByComparingTo("50");
        assertThat(balance(com.remotiex.clinicos.domain.enumeration.LedgerAccountType.PATIENT_CREDIT)).isEqualByComparingTo("50");
        pay("50");
        assertThat(balance(com.remotiex.clinicos.domain.enumeration.LedgerAccountType.PATIENT_CREDIT)).isEqualByComparingTo("0");
        assertThat(balance(com.remotiex.clinicos.domain.enumeration.LedgerAccountType.CLINIC_CASH)).isEqualByComparingTo("400");
    }

    /** A walkout already owes 300; the forgotten service adds 100 to it. */
    @Test
    void itAddsToADebt() {
        done();
        addLate(UUID.randomUUID());
        assertLedger("0", "400", "250", "150");
        pay("400");
        assertLedger("400", "0", "250", "150");
    }

    @Test
    void sendingItTwiceAddsItOnce() {
        pay("300");
        done();
        UUID id = UUID.randomUUID();
        addLate(id);
        assertThat(addLate(id).totalDue()).isEqualByComparingTo("400");
        assertLedger("300", "100", "250", "150");
    }

    @Test
    void onlyTheDeskAndOnlyAfterTheVisit() {
        assertRefused("visitnotdone", () -> addLate(UUID.randomUUID()));
        done();
        signIn(doctor);
        assertForbidden(() -> addLate(UUID.randomUUID()));
        Long other = anotherClinic().getId();
        em.flush();
        signIn(OWNER);
        assertThatThrownBy(() -> checkout.addAfterDone(other, bookingId, new AddBookingLineVM())).isInstanceOf(
            ResponseStatusException.class
        );
    }

    private BillSummaryDtoEx addLate(UUID clientId) {
        AddBookingLineVM vm = new AddBookingLineVM();
        vm.setServiceItemId(procedure.getId());
        vm.setClientId(clientId);
        return checkout.addAfterDone(clinicId, bookingId, vm);
    }
}
