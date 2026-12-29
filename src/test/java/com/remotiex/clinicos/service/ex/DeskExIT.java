package com.remotiex.clinicos.service.ex;

import static com.remotiex.clinicos.service.ex.BillingServiceExIT.assertRefused;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.remotiex.clinicos.domain.*;
import com.remotiex.clinicos.domain.enumeration.*;
import com.remotiex.clinicos.service.ex.dto.*;
import com.remotiex.clinicos.web.rest.ex.vm.CancelBookingVM;
import com.remotiex.clinicos.web.rest.ex.vm.CreateBookingVM;
import com.remotiex.clinicos.web.rest.ex.vm.DayCloseVM;
import com.remotiex.clinicos.web.rest.ex.vm.NoShowsVM;
import com.remotiex.clinicos.web.rest.ex.vm.PayoutVM;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** What the desk does around the visits: no-shows, the waitlist, substitutes, and the patient's own page. */
class DeskExIT extends AbstractVisitExIT {

    @Autowired
    private DayCloseServiceEx dayClose;

    @Autowired
    private SettlementServiceEx settlements;

    @Autowired
    private WaitlistServiceEx waitlist;

    @Autowired
    private SubstitutionServiceEx substitutions;

    @Autowired
    private BookingServiceEx bookingService;

    @Autowired
    private QueueServiceEx queue;

    @Autowired
    private ShiftInstanceServiceEx shifts;

    @Autowired
    private PublicBookingServiceEx publicBookings;

    @Autowired
    private ClinicSettingsServiceEx settings;

    @Autowired
    private ClinicAuditServiceEx auditLog;

    @Autowired
    private DoctorOverviewServiceEx overview;

    @Autowired
    private ClinicClockEx clock;

    private ShiftInstance next;
    private PatientProfile mona;
    private PatientProfile omar;

    @BeforeEach
    void anEmptyShiftWithOneSeat() {
        next = shiftOn(clock.today().plusDays(1)).capacity(1).nextQueueNumber(1);
        mona = patient("201055500911", "Mona");
        omar = patient("201055500912", "Omar");
        em.flush();
    }

    // --- No-shows ---

    @Test
    void theDeskMarksWhoNeverCame() {
        next.setDate(clock.today());
        next.setCapacity(5);
        Long came = book(mona, exam).bookingId();
        Long paid = book(omar, exam).bookingId();
        Long absent = book(patient("201055500913", "Absent"), exam).bookingId();
        Long unseen = book(patient("201055500914", "Late booking"), exam).bookingId();
        queue.checkIn(clinicId, came);
        bookingId = paid;
        pay("300");
        em.flush();

        assertThat(dayClose.preview(clinicId, clock.today()).notArrived())
            .extracting(DayClosePreviewDtoEx.NotArrivedDtoEx::patientName)
            .containsExactly("Absent", "Late booking");
        signIn(receptionist());
        var left = dayClose.markNoShows(clinicId, new NoShowsVM(clock.today(), Set.of(absent, came, paid)));
        assertThat(left.notArrived()).extracting(DayClosePreviewDtoEx.NotArrivedDtoEx::bookingId).containsExactly(unseen);
        assertThat(state(absent)).isEqualTo(BookingState.NO_SHOW);
        assertThat(state(came)).isEqualTo(BookingState.CHECKED_IN);
        assertThat(state(paid)).isEqualTo(BookingState.CONFIRMED);
        assertRefused("dayinfuture", () -> dayClose.markNoShows(clinicId, new NoShowsVM(clock.today().plusDays(1), Set.of())));
        signIn(doctor);
        assertForbidden(() -> dayClose.markNoShows(clinicId, new NoShowsVM(clock.today(), Set.of())));
    }

    // --- The drawer ---

    @Test
    void onlyCashIsExpectedInTheDrawer() {
        pay("100");
        Long transfer = pay("50", PaymentMethod.INSTAPAY);
        pay("40", PaymentMethod.WALLET);
        pay("30", PaymentMethod.CARD_POS);
        assertDrawer("100");

        correct(transfer, "60");
        assertDrawer("100");
        correct(transfer, "0");
        assertDrawer("100");
        assertThat(balance(LedgerAccountType.DOCTOR_PAYABLE).negate()).as("the split ignores the method").isEqualByComparingTo("102");

        payDoctor("25", false);
        assertDrawer("100");
        payDoctor("20", true);
        assertThat(auditOf("Settlement"))
            .extracting(AuditLog::getAfterJson)
            .containsExactly("amount=25; paidFrom=other", "amount=20; paidFrom=drawer");
        assertDrawer("80");

        DayCloseVM vm = new DayCloseVM();
        vm.setDate(clock.today());
        vm.setCountedCash(new BigDecimal("80"));
        assertThat(dayClose.close(clinicId, vm).discrepancy()).isEqualByComparingTo("0");
    }

    // --- Waitlist ---

    @Test
    void aFreedSeatGoesToSomeoneWaiting() {
        PatientProfile third = patient("201055500913", "Third");
        assertRefused("shiftnotfull", () -> join(omar));
        Long booking = book(mona, exam).bookingId();
        assertRefused("duplicatebooking", () -> join(mona));
        join(omar);
        join(third);
        assertThat(join(omar))
            .as("asking twice keeps the place")
            .extracting(WaitlistEntryDtoEx::patientName)
            .containsExactly("Omar", "Third");
        assertThat(shifts.getInstance(clinicId, next.getId()).waiting()).isEqualTo(2);

        queue.cancel(clinicId, booking, new CancelBookingVM());
        em.flush();
        BookingDtoEx booked = book(omar, exam);
        assertThat(booked.source()).isEqualTo(BookingSource.WAITLIST);
        assertThat(waitlist.list(clinicId, next.getId())).extracting(WaitlistEntryDtoEx::patientName).containsExactly("Third");
    }

    @Test
    void whoeverLeavesAndComesBackGoesToTheEnd() {
        book(patient("201055500913", "Booked"), exam);
        Long omarsPlace = join(omar).getFirst().id();
        join(mona);
        assertThat(waitlist.leave(clinicId, next.getId(), omarsPlace))
            .extracting(WaitlistEntryDtoEx::patientName)
            .containsExactly("Mona");
        assertThat(join(omar)).extracting(WaitlistEntryDtoEx::patientName).containsExactly("Mona", "Omar");
    }

    @Test
    void theWaitlistStaysInItsClinic() {
        Clinic other = anotherClinic();
        em.flush();
        assertForbidden(() -> waitlist.list(other.getId(), next.getId()));
        next.setClinic(other);
        em.flush();
        assertThatThrownBy(() -> waitlist.list(clinicId, next.getId())).isInstanceOf(ResponseStatusException.class);
        signIn(doctor);
        assertForbidden(() -> join(omar));
    }

    // --- Substitutes ---

    /** The substitute charges 350 for the same exam and gets half of it. */
    @Test
    void theSubstituteIsPaidForTheVisitsTheyTake() {
        exam.setDoctorMember(doctor);
        next.setCapacity(5);
        ClinicMember substitute = substitute();
        save(service("كشف", "350").doctorMember(substitute));
        Long stays = book(mona, exam).bookingId();
        Long leaves = book(omar, exam).bookingId();
        em.flush();

        signIn(receptionist());
        ShiftInstanceDtoEx changed = substitutions.changeDoctor(clinicId, next.getId(), substitute.getId());
        assertThat(changed.doctorName()).isEqualTo("Other doctor");
        assertThat(changed.replacedDoctorName()).isEqualTo("Doctor");
        List<SubstitutionOfferDtoEx> offers = substitutions.offers(clinicId, next.getId());
        assertThat(offers)
            .hasSize(2)
            .allSatisfy(o -> assertThat(o.priceDelta()).isEqualByComparingTo("50"));
        assertThat(billing.totalDue(stays)).as("not before the patient agrees").isEqualByComparingTo("300");

        substitutions.answer(clinicId, next.getId(), offers.get(0).id(), true);
        substitutions.answer(clinicId, next.getId(), offers.get(1).id(), false);
        assertRefused("alreadyanswered", () -> substitutions.answer(clinicId, next.getId(), offers.get(0).id(), false));
        assertThat(state(leaves)).isEqualTo(BookingState.CANCELLED_CLINIC);
        assertThat(billing.totalDue(stays)).isEqualByComparingTo("350");

        bookingId = stays;
        pay("350");
        assertLedger("350", "0", "175", "175");
        assertThat(
            em
                .createQuery("select a.doctorMember.id from LedgerAccount a where a.clinic.id = :c and a.type = :t", Long.class)
                .setParameter("c", clinicId)
                .setParameter("t", LedgerAccountType.DOCTOR_PAYABLE)
                .getResultList()
        ).containsExactly(substitute.getId());
        assertRefused("shiftstarted", () -> substitutions.changeDoctor(clinicId, next.getId(), doctor.getId()));
    }

    @Test
    void thePlannedDoctorCanTakeTheShiftBack() {
        exam.setDoctorMember(doctor);
        ClinicMember substitute = substitute();
        save(service("كشف", "350").doctorMember(substitute));
        Long booking = book(mona, exam).bookingId();
        em.flush();
        substitutions.changeDoctor(clinicId, next.getId(), substitute.getId());
        substitutions.answer(clinicId, next.getId(), substitutions.offers(clinicId, next.getId()).getFirst().id(), true);
        em.flush();

        ShiftInstanceDtoEx back = substitutions.changeDoctor(clinicId, next.getId(), doctor.getId());
        assertThat(back.replacedDoctorName()).isNull();
        assertThat(substitutions.offers(clinicId, next.getId())).isEmpty();
        assertThat(billing.totalDue(booking)).isEqualByComparingTo("300");
        assertThat(auditOf("ShiftInstance")).extracting(AuditLog::getAction).containsExactly("SUBSTITUTE", "SUBSTITUTE");
    }

    @Test
    void notJustAnyoneCanTakeAShift() {
        ClinicMember noPaySet = anotherDoctor();
        em.flush();
        assertRefused("noagreement", () -> substitutions.changeDoctor(clinicId, next.getId(), noPaySet.getId()));
        assertThat(substitutions.doctors(clinicId, next.getId())).extracting(DoctorChoiceDtoEx::memberId).containsExactly(noPaySet.getId());
        agreementFor(noPaySet);
        noPaySet.setStatus(MemberStatus.DEACTIVATED);
        em.flush();
        assertThat(substitutions.doctors(clinicId, next.getId())).isEmpty();
        assertRefused("invaliddoctor", () -> substitutions.changeDoctor(clinicId, next.getId(), noPaySet.getId()));
        noPaySet.setStatus(MemberStatus.ACTIVE);
        ShiftInstance theirs = shiftOn(next.getDate()).startTime("21:00").endTime("23:00").doctorMember(noPaySet);
        em.flush();
        assertRefused("doctorbusy", () -> substitutions.changeDoctor(clinicId, next.getId(), noPaySet.getId()));
        theirs.setStartTime("22:00");
        em.flush();
        substitutions.changeDoctor(clinicId, next.getId(), noPaySet.getId());
        assertRefused("shiftstarted", () -> substitutions.changeDoctor(clinicId, shift.getId(), noPaySet.getId()));
        signIn(doctor);
        assertForbidden(() -> substitutions.changeDoctor(clinicId, next.getId(), doctor.getId()));
    }

    // --- The patient's page ---

    @Test
    void thePatientReadsTheirBookingAndAcceptsThePolicy() {
        publish("{\"notes\":\"one\"}");
        BookingDtoEx booking = book(mona, exam);
        String token = booking.publicToken();
        assertThat(token).hasSize(32);

        PublicBookingDtoEx page = publicBookings.view(token);
        assertThat(page.doctorName()).isEqualTo("Doctor");
        assertThat(page.price()).isEqualByComparingTo("300");
        assertThat(page.toString()).doesNotContain("Mona", "201055500911");
        assertThat(page.policy().acceptedAt()).isNull();

        publish("{\"notes\":\"two\"}");
        assertThatThrownBy(() -> publicBookings.acceptPolicy(token, 1))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(e -> ((ResponseStatusException) e).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);
        var accepted = publicBookings.acceptPolicy(token, 2).policy();
        assertThat(accepted.acceptedAt()).isNotNull();
        assertThat(publicBookings.acceptPolicy(token, 2).policy().acceptedAt()).isEqualTo(accepted.acceptedAt());

        publish("{\"notes\":\"three\"}");
        assertThat(publicBookings.view(token).policy().contentJson()).as("what they agreed to").contains("two");
        em.flush();
        assertThat(queue.getQueue(clinicId, next.getId()).getFirst().policyAcceptedAt()).isNotNull();
        assertThatThrownBy(() -> publicBookings.view("nope")).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void aCancelledBookingCannotBeAcceptedAndADoctorNeverGetsTheLink() {
        publish("{}");
        BookingDtoEx booking = book(mona, exam);
        em.flush();
        assertThat(queue.getQueue(clinicId, next.getId()).getFirst().publicToken()).isEqualTo(booking.publicToken());
        queue.cancel(clinicId, booking.bookingId(), new CancelBookingVM());
        assertRefused("bookingclosed", () -> publicBookings.acceptPolicy(booking.publicToken(), 1));
        em.flush();
        signIn(doctor);
        assertThat(queue.getQueue(clinicId, next.getId()).getFirst().publicToken()).isNull();
    }

    // --- Audit log and the doctor's clinics ---

    @Test
    void onlyTheOwnerReadsTheAuditLog() {
        pay("300");
        assertThat(auditLog.list(clinicId, 0).getContent().getFirst())
            .extracting(AuditEntryDtoEx::entity, AuditEntryDtoEx::action, AuditEntryDtoEx::actor, AuditEntryDtoEx::after)
            .containsExactly("Payment", "RECORD", "Owner", "booking=" + bookingId + "; amount=300");
        Clinic other = anotherClinic();
        em.flush();
        assertForbidden(() -> auditLog.list(other.getId(), 0));
        signIn(receptionist());
        assertForbidden(() -> auditLog.list(clinicId, 0));
    }

    @Test
    void aDoctorSeesEachClinicOnItsOwn() {
        pay("300");
        next.setCapacity(5);
        book(mona, exam);
        Clinic other = anotherClinic();
        save(member(other, MemberRole.DOCTOR, doctor.getUserProfile()));
        em.flush();
        signIn(doctor);
        DoctorOverviewDtoEx mine = overview.overview();
        assertThat(mine.shifts()).extracting(DoctorOverviewDtoEx.ShiftDtoEx::date).containsExactly(shift.getDate(), next.getDate());
        assertThat(mine.shifts().getLast().booked()).isEqualTo(1);
        assertThat(mine.clinics()).extracting(DoctorOverviewDtoEx.EarningsDtoEx::clinicName).containsExactly("Payment IT", "Other");
        assertThat(mine.clinics().getFirst().earned()).isEqualByComparingTo("180");
        assertThat(mine.clinics().getFirst().balance()).isEqualByComparingTo("180");
        assertThat(mine.clinics().getLast().balance()).isEqualByComparingTo("0");
    }

    // --- Helpers ---

    private BookingDtoEx book(PatientProfile who, ServiceItem service) {
        CreateBookingVM vm = new CreateBookingVM();
        vm.setShiftInstanceId(next.getId());
        vm.setProfileId(who.getId());
        vm.setVisitTypeServiceId(service.getId());
        em.flush();
        BookingDtoEx booked = bookingService.create(clinicId, vm);
        // Claiming the number clears the persistence context.
        next = em.find(ShiftInstance.class, next.getId());
        clinic = em.find(Clinic.class, clinicId);
        doctor = em.find(ClinicMember.class, doctor.getId());
        exam = em.find(ServiceItem.class, exam.getId());
        return booked;
    }

    private List<WaitlistEntryDtoEx> join(PatientProfile who) {
        List<WaitlistEntryDtoEx> list = waitlist.join(clinicId, next.getId(), who.getId());
        em.flush();
        return list;
    }

    private void publish(String content) {
        var vm = new com.remotiex.clinicos.web.rest.ex.vm.ClinicPolicyVM();
        vm.setContentJson(content);
        settings.publishPolicy(clinicId, vm);
        em.flush();
    }

    private void payDoctor(String amount, boolean fromDrawer) {
        PayoutVM vm = new PayoutVM();
        vm.setAmount(new BigDecimal(amount));
        vm.setFromDrawer(fromDrawer);
        settlements.payout(clinicId, doctor.getId(), vm);
    }

    private void assertDrawer(String expected) {
        em.flush();
        assertThat(dayClose.preview(clinicId, clock.today()).expectedCash()).isEqualByComparingTo(expected);
    }

    private BookingState state(Long booking) {
        return em.find(Booking.class, booking).getState();
    }

    private ClinicMember substitute() {
        ClinicMember substitute = anotherDoctor();
        agreementFor(substitute);
        return substitute;
    }

    private void agreementFor(ClinicMember member) {
        save(
            new CompensationAgreement()
                .clinic(clinic)
                .doctorMember(member)
                .model(CompModel.PERCENTAGE)
                .paramsJson("{\"doctor_pct\":50}")
                .effectiveFrom(LocalDate.of(2020, 1, 1))
        );
    }

    private ServiceItem service(String name, String price) {
        return new ServiceItem().clinic(clinic).kind(ServiceKind.KASHF).nameAr(name).price(new BigDecimal(price)).active(true);
    }
}
