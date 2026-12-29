package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.repository.ex.ExportRepositoryEx;
import com.remotiex.clinicos.repository.ex.ExportRepositoryEx.LineRow;
import com.remotiex.clinicos.repository.ex.ExportRepositoryEx.PaymentRow;
import com.remotiex.clinicos.service.ex.util.CsvEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * An owner taking their clinic's data out as CSV. The file is finished before anything is sent, so an owner never
 * gets one that stops halfway and looks complete. A year per file keeps it small enough for that.
 */
@Service
@Transactional
public class ExportServiceEx {

    static final int MAX_DAYS = 366;

    private static final String ENTITY_NAME = "Export";

    private final TenantContextEx tenant;
    private final ExportRepositoryEx rows;
    private final AuditLogRecorderEx audit;
    private final ClinicClockEx clock;

    public ExportServiceEx(TenantContextEx tenant, ExportRepositoryEx rows, AuditLogRecorderEx audit, ClinicClockEx clock) {
        this.tenant = tenant;
        this.rows = rows;
        this.audit = audit;
        this.clock = clock;
    }

    /** @param from the first day and {@code to} the last. Patients have no dates, so theirs are ignored. */
    public byte[] export(Long clinicId, ExportTypeEx type, LocalDate from, LocalDate to, String language) {
        ClinicMember owner = tenant.requireOwner(clinicId);
        if (type != ExportTypeEx.PATIENTS && (from == null || to == null || to.isBefore(from) || !to.isBefore(from.plusDays(MAX_DAYS)))) {
            throw new BadRequestAlertException("Choose a period of up to a year", ENTITY_NAME, "invalidperiod");
        }
        ExportTextEx text = ExportTextEx.of(language);
        CsvEx csv = new CsvEx();
        int count = switch (type) {
            case PATIENTS -> patients(csv, text, clinicId);
            case VISITS -> visits(csv, text, clinicId, from, to);
            case PAYMENTS -> payments(csv, text, clinicId, from, to);
            case SETTLEMENTS -> settlements(csv, text, clinicId, from, to);
        };
        String period = type == ExportTypeEx.PATIENTS ? "" : "from=" + from + "; to=" + to + "; ";
        audit.record(owner.getClinic(), owner.getUserProfile(), ENTITY_NAME, clinicId, type.name(), null, period + "rows=" + count);
        return csv.toBytes();
    }

    private int patients(CsvEx csv, ExportTextEx text, Long clinicId) {
        csv.row(text.patients());
        var found = rows.patients(clinicId);
        found.forEach(p ->
            csv.row(
                p.getId(),
                p.getFileNumber(),
                p.getName(),
                CsvEx.phone(p.getPhone()),
                p.getBirthYear(),
                text.gender(p.getGender()),
                text.yesNo(p.getBlocked()),
                p.getBlockReason()
            )
        );
        return found.size();
    }

    private int visits(CsvEx csv, ExportTextEx text, Long clinicId, LocalDate from, LocalDate to) {
        Map<Long, List<LineRow>> lines = rows.lines(clinicId, from, to).stream().collect(Collectors.groupingBy(LineRow::getBookingId));
        Map<Long, BigDecimal> paid = rows
            .payments(clinicId, from, to)
            .stream()
            .collect(Collectors.toMap(PaymentRow::getBookingId, PaymentRow::getAmount, BigDecimal::add));
        csv.row(text.visits());
        var found = rows.visits(clinicId, from, to);
        found.forEach(v -> {
            List<LineRow> bill = lines.getOrDefault(v.getId(), List.of());
            BigDecimal price = bill.stream().map(LineRow::getPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal discount = bill
                .stream()
                .map(l -> l.getDiscount() != null ? l.getDiscount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            csv.row(
                v.getId(),
                v.getDate(),
                v.getShiftStart(),
                v.getQueueNumber(),
                v.getPatient(),
                CsvEx.phone(v.getPhone()),
                v.getDoctor(),
                text.state(v.getState()),
                bill.stream().map(LineRow::getService).collect(Collectors.joining(" + ")),
                discount,
                price.subtract(discount),
                paid.getOrDefault(v.getId(), BigDecimal.ZERO)
            );
        });
        return found.size();
    }

    private int payments(CsvEx csv, ExportTextEx text, Long clinicId, LocalDate from, LocalDate to) {
        csv.row(text.payments());
        var found = rows.payments(clinicId, from, to);
        found.forEach(p ->
            csv.row(
                p.getId(),
                p.getBookingId(),
                p.getDate(),
                time(p.getAt()),
                p.getPatient(),
                CsvEx.phone(p.getPhone()),
                p.getDoctor(),
                text.method(p.getMethod()),
                p.getAmount(),
                p.getReceiptNo(),
                p.getRecordedBy()
            )
        );
        return found.size();
    }

    /** In the ledger a minus means the clinic owes the doctor. Two columns say it without a sign to explain. */
    private int settlements(CsvEx csv, ExportTextEx text, Long clinicId, LocalDate from, LocalDate to) {
        csv.row(text.settlements());
        var found = rows.settlements(clinicId, clock.startOfDay(from), clock.endOfDayExclusive(to));
        found.forEach(e ->
            csv.row(
                e.getId(),
                time(e.getAt()),
                e.getDoctor(),
                text.kind(e.getKind()),
                e.getBookingId(),
                e.getAmount().negate().max(BigDecimal.ZERO),
                e.getAmount().max(BigDecimal.ZERO),
                typedNote(e.getMemo())
            )
        );
        return found.size();
    }

    /** A memo is our own English words, then what a person typed, if anything: {@code payout — for December}. */
    private static String typedNote(String memo) {
        int dash = memo != null ? memo.indexOf(" — ") : -1;
        return dash >= 0 ? memo.substring(dash + 3) : null;
    }

    private String time(Instant at) {
        return at != null ? DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").format(at.atZone(clock.zone())) : null;
    }
}
