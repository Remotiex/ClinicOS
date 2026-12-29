package com.remotiex.clinicos.service.ex;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.remotiex.clinicos.domain.*;
import com.remotiex.clinicos.domain.enumeration.*;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.PayoutVM;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.server.ResponseStatusException;

class ExportServiceExIT extends AbstractVisitExIT {

    @Autowired
    private ExportServiceEx exports;

    @Autowired
    private SettlementServiceEx settlements;

    @Autowired
    private ClinicClockEx clock;

    private LocalDate day;

    @BeforeEach
    void clinicDay() {
        day = clock.today();
        shift.setDate(day);
    }

    @Test
    void patientsWithTheirPhoneAndBlock() {
        profile.fileNumber("=HYPERLINK(\"x\")").birthYear(1990).gender("F");
        account.isBlocked(true).blockReason("missed, twice");
        em.flush();

        assertThat(export(ExportTypeEx.PATIENTS, "en")).containsExactly(
            "Patient ID,File number,Name,Phone,Birth year,Gender,Blocked,Block reason",
            profile.getId() + ",\"'=HYPERLINK(\"\"x\"\")\",Patient,0105 550 0903,1990,Female,Yes,\"missed, twice\""
        );
        assertThat(export(ExportTypeEx.PATIENTS, "ar").getFirst()).startsWith("كود المريض,رقم الملف,الاسم");
    }

    @Test
    void visitsWithWhatIsBilledAndPaid() {
        addProcedure();
        pay("250");
        em.flush();

        List<String> file = export(ExportTypeEx.VISITS, "en");
        assertThat(file).hasSize(2);
        assertThat(file.getLast()).isEqualTo(
            bookingId + "," + day + ",09:00,,Patient,0105 550 0903,Doctor,Served,كشف + إجراء,0.00,400.00,250.00"
        );
    }

    @Test
    void aCorrectedPaymentIsOneRowWithTheNewAmount() {
        Long paymentId = pay("300");
        correct(paymentId, "200");
        em.flush();

        List<String> file = export(ExportTypeEx.PAYMENTS, "en");
        assertThat(file).hasSize(2);
        assertThat(file.getLast())
            .startsWith(paymentId + "," + bookingId + "," + day + ",")
            .contains(",Cash,200.00,")
            .endsWith(",Owner");
    }

    /** The file has to add up to the number both sides see on the settlement screen. */
    @Test
    void settlementsAddUpToTheSettlementScreen() {
        Long paymentId = pay("300");
        correct(paymentId, "200");
        PayoutVM payout = new PayoutVM();
        payout.setFromDrawer(false);
        payout.setAmount(new BigDecimal("50"));
        payout.setNote("=cash");
        settlements.payout(clinicId, doctor.getId(), payout);
        em.flush();

        List<String[]> cells = export(ExportTypeEx.SETTLEMENTS, "en")
            .stream()
            .skip(1)
            .map(row -> row.split(",", -1))
            .toList();
        BigDecimal net = cells
            .stream()
            .map(c -> new BigDecimal(c[6]).subtract(new BigDecimal(c[5])))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertThat(net).isEqualByComparingTo("-70");
        assertThat(net).isEqualByComparingTo(settlements.report(clinicId, doctor.getId(), day, day).net());
        assertThat(cells)
            .extracting(c -> c[3])
            .containsExactly("Visit payment", "Correction", "Visit payment", "Payout");
        assertThat(cells)
            .extracting(c -> c[7])
            .containsExactly("", "test", "", "'=cash");
    }

    @Test
    void anotherClinicIsNeverInTheFile() {
        Clinic other = save(
            new Clinic()
                .name("Other")
                .slug("export-other")
                .confirmationMode(ConfirmationMode.AUTO)
                .queuePolicy(QueuePolicy.STRICT_NUMBER)
                .firstVisitFeeScope(FirstVisitFeeScope.NONE)
                .createdAt(Instant.now())
        );
        PatientAccount phone = save(new PatientAccount().clinic(other).phone("201055500904").isBlocked(false));
        save(new PatientProfile().clinic(other).account(phone).fullName("Stranger"));
        em.flush();

        assertThat(export(ExportTypeEx.PATIENTS, "en"))
            .hasSize(2)
            .noneMatch(row -> row.contains("Stranger"));
        assertThatThrownBy(() -> exports.export(other.getId(), ExportTypeEx.PATIENTS, null, null, "en")).isInstanceOf(
            ResponseStatusException.class
        );
    }

    @ParameterizedTest
    @EnumSource(value = MemberRole.class, names = "OWNER", mode = EnumSource.Mode.EXCLUDE)
    void onlyTheOwnerExports(MemberRole role) {
        em.createQuery("update ClinicMember m set m.role = :role where m.userProfile.fullName = 'Owner' and m.clinic.id = :id")
            .setParameter("role", role)
            .setParameter("id", clinicId)
            .executeUpdate();
        em.clear();
        assertThatThrownBy(() -> export(ExportTypeEx.PATIENTS, "en"))
            .isInstanceOf(ResponseStatusException.class)
            .hasMessageContaining("403");
    }

    @Test
    void aPeriodIsAtMostAYear() {
        assertThat(exports.export(clinicId, ExportTypeEx.VISITS, day.minusDays(365), day, "en")).isNotEmpty();
        refused(day.minusDays(366), day);
        refused(day, day.minusDays(1));
        refused(null, day);
    }

    @Test
    void eachExportIsAudited() {
        export(ExportTypeEx.PATIENTS, "en");
        export(ExportTypeEx.VISITS, "ar");
        em.flush();
        assertThat(
            em
                .createQuery("select l from AuditLog l where l.clinic.id = :id and l.entityName = 'Export' order by l.id", AuditLog.class)
                .setParameter("id", clinicId)
                .getResultList()
        )
            .extracting(l -> l.getActorLogin() + " " + l.getAction() + " " + l.getAfterJson())
            .containsExactly(OWNER + " PATIENTS rows=1", OWNER + " VISITS from=" + day + "; to=" + day + "; rows=1");
    }

    private void refused(LocalDate from, LocalDate to) {
        assertThatThrownBy(() -> exports.export(clinicId, ExportTypeEx.VISITS, from, to, "en")).isInstanceOf(
            BadRequestAlertException.class
        );
    }

    private List<String> export(ExportTypeEx type, String language) {
        String file = new String(exports.export(clinicId, type, day, day, language), StandardCharsets.UTF_8);
        assertThat(file).startsWith("\uFEFF");
        return Arrays.asList(file.substring(1).split("\r\n"));
    }
}
