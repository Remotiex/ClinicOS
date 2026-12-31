package com.remotiex.clinicos.service.ex;

import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.domain.AuditLog;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMessage;
import com.remotiex.clinicos.domain.PaymentComplaint;
import com.remotiex.clinicos.domain.Receipt;
import com.remotiex.clinicos.web.rest.ex.vm.AddClinicVM;
import com.remotiex.clinicos.web.rest.ex.vm.OpenComplaintVM;
import com.remotiex.clinicos.web.rest.ex.vm.ResolveComplaintVM;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** The admin console counts by these dates, and a date that wasn't recorded can't be recovered. */
class RecordedDatesExIT extends AbstractVisitExIT {

    @Autowired
    private ClinicOnboardingServiceEx onboarding;

    @Autowired
    private ComplaintServiceEx complaints;

    private Instant start;

    @BeforeEach
    void startClock() {
        start = Instant.now();
    }

    @Test
    void aNewClinicHasItsCreationDate() {
        AddClinicVM vm = new AddClinicVM();
        vm.setName("Second branch");
        Long id = onboarding.addClinicForCurrentUser(vm).clinicId();
        em.flush();
        assertThat(em.find(Clinic.class, id).getCreatedAt()).isBetween(start, Instant.now());
    }

    @Test
    void aQueuedReceiptMessageHasACreationDateButNoSentDate() {
        ClinicMessage message = receiptOfAPayment().getMessage();
        assertThat(message.getCreatedAt()).isBetween(start, Instant.now());
        assertThat(message.getSentAt()).isNull();
    }

    @Test
    void anAuditEntryNamesTheSignedInLogin() {
        receiptOfAPayment();
        assertThat(em.createQuery("from AuditLog where clinic.id = :id", AuditLog.class).setParameter("id", clinicId).getResultList())
            .isNotEmpty()
            .allSatisfy(entry -> assertThat(entry.getActorLogin()).isEqualTo(OWNER));
    }

    @Test
    void aComplaintIsDatedWhenOpenedAndWhenResolved() {
        OpenComplaintVM open = new OpenComplaintVM();
        open.setClaimedAmount(new BigDecimal("200"));
        Long id = complaints.openFromReceipt(receiptOfAPayment().getPublicToken(), open).id();
        em.flush();
        PaymentComplaint complaint = em.find(PaymentComplaint.class, id);
        assertThat(complaint.getCreatedAt()).isBetween(start, Instant.now());
        assertThat(complaint.getResolvedAt()).isNull();

        ResolveComplaintVM resolve = new ResolveComplaintVM();
        resolve.setAction(ResolveComplaintVM.Action.DISMISS);
        resolve.setReason("checked");
        complaints.resolve(clinicId, id, resolve);
        em.flush();
        assertThat(complaint.getResolvedAt()).isBetween(complaint.getCreatedAt(), Instant.now());
    }

    private Receipt receiptOfAPayment() {
        pay("300");
        em.flush();
        return em.createQuery("from Receipt where clinic.id = :id", Receipt.class).setParameter("id", clinicId).getSingleResult();
    }
}
