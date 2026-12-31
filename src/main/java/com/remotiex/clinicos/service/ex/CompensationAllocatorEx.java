package com.remotiex.clinicos.service.ex;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.remotiex.clinicos.domain.BookingLine;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.CompensationAgreement;
import com.remotiex.clinicos.domain.ServiceItem;
import com.remotiex.clinicos.domain.enumeration.CompModel;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.ServiceKind;
import com.remotiex.clinicos.repository.ex.CompensationAgreementRepositoryEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * Splits collected money between clinic and doctor.
 *
 * <p><b>Allocation is PER LINE, not on the lump total.</b> Each billed service carries its own split
 * rule, so the money is divided line by line and the shares summed. Three spec rules make this
 * mandatory — a single percentage applied to the whole payment violates all of them:
 * <ul>
 *   <li><b>FR-18</b> — the percentage may differ <i>per visit type</i>: {@code {"by_kind":{"procedure":70}}}.</li>
 *   <li><b>FR-64</b> — the first-visit fee (فتح ملف) has its own rule and
 *       <i>"must never silently ride inside the كشف split"</i>. It pays for admin, so it defaults to
 *       <b>100% clinic</b> unless {@code by_kind} explicitly says otherwise.</li>
 *   <li><b>FR-44</b> — mid-visit additions "split per their own compensation rule".</li>
 * </ul>
 *
 * <p><b>Allocation happens at posting time, from the agreement effective on the VISIT DATE</b> — never
 * today's. Changing an agreement later must never rewrite history.
 *
 * <p>SALARY and HYBRID doctors get nothing from a visit itself: {@code SalaryServiceEx} posts their month.
 */
@Service
public class CompensationAllocatorEx {

    /** FR-64: the file-opening fee pays for admin, so by default none of it is the doctor's. */
    private static final BigDecimal FILE_FEE_DEFAULT_DOCTOR_PCT = BigDecimal.ZERO;

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final int MONEY_SCALE = 2;

    private final CompensationAgreementRepositoryEx compensationRepositoryEx;
    private final ObjectMapper objectMapper;

    public CompensationAllocatorEx(CompensationAgreementRepositoryEx compensationRepositoryEx, ObjectMapper objectMapper) {
        this.compensationRepositoryEx = compensationRepositoryEx;
        this.objectMapper = objectMapper;
    }

    /** How one collected amount divides. {@code clinicShare + doctorShare == amount}, exactly, always. {@code model} and {@code agreement} are null for the owner. */
    public record Split(BigDecimal clinicShare, BigDecimal doctorShare, CompModel model, CompensationAgreement agreement) {}

    /** What a visit to the owner brings in: there is nobody to share it with. */
    static Split allToClinic(BigDecimal amount) {
        return new Split(amount, BigDecimal.ZERO, null, null);
    }

    /**
     * @param amount the money actually being posted — may be a PARTIAL payment or a balance-due
     *               remainder, so it is spread across the lines pro-rata by their net value.
     * @param lines  the visit's billed lines. Empty ⇒ falls back to the base percentage on the whole
     *               amount (nothing to allocate against).
     */
    public Split split(Long clinicId, Long doctorMemberId, LocalDate visitDate, BigDecimal amount, List<BookingLine> lines) {
        CompensationAgreement agreement = effectiveOn(clinicId, doctorMemberId, visitDate);

        BigDecimal doctorShare = switch (agreement.getModel()) {
            case PERCENTAGE -> doctorShareByLine(agreement, amount, lines);
            // Renting doctor: the visit money is 100% his, whatever the service. The clinic earns
            // rent separately (SHIFT_RENT_ACCRUAL) — that is what makes settlement bidirectional (FR-53).
            case SHIFT_RENT -> amount;
            // Paid by the month (see SalaryServiceEx), so a visit's money is all the clinic's.
            case SALARY, HYBRID -> BigDecimal.ZERO;
        };

        // The clinic absorbs any rounding drift, so the two shares ALWAYS sum to the posted amount
        // exactly — the ledger's sum-to-zero invariant depends on it.
        BigDecimal clinicShare = amount.subtract(doctorShare);
        return new Split(clinicShare, doctorShare, agreement.getModel(), agreement);
    }

    /**
     * Splits the next {@code amount} posted for a visit, given what was already posted for it.
     *
     * <p>Splitting each payment on its own goes wrong when a service is added after a payment: the new
     * money would be spread over lines that are already paid. Example: 400 paid at 60%, then a 100 procedure
     * at 70% is added and paid. On its own the 100 gives the doctor 62; the visit owes him 70. So the
     * running total is split, and this posting makes up the difference.
     *
     * <p>Once the bill is covered the doctor's total is exact. Before that, a posting never takes money back
     * from either side; later payments even it out.
     *
     * @param postedTotal  already split between clinic and doctor for this visit
     * @param postedDoctor the doctor's part of {@code postedTotal}
     */
    public Split splitNext(
        Long clinicId,
        Long doctorMemberId,
        LocalDate visitDate,
        BigDecimal amount,
        List<BookingLine> lines,
        BigDecimal postedTotal,
        BigDecimal postedDoctor
    ) {
        if (amount.signum() == 0) {
            return split(clinicId, doctorMemberId, visitDate, amount, lines);
        }
        BigDecimal runningTotal = postedTotal.add(amount);
        Split target = split(clinicId, doctorMemberId, visitDate, runningTotal, lines);
        BigDecimal doctorShare = target.doctorShare().subtract(postedDoctor);

        BigDecimal due = lines.stream().map(CompensationAllocatorEx::net).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (runningTotal.compareTo(due) < 0) {
            doctorShare = doctorShare.max(BigDecimal.ZERO).min(amount);
        }
        return new Split(amount.subtract(doctorShare), doctorShare, target.model(), target.agreement());
    }

    /**
     * Spread {@code amount} across the lines pro-rata by net value, applying each line's own percentage.
     *
     * <p>Worked example — كشف 400 (doctor 60%) + فتح ملف 50 (file fee), paid 450:
     * <pre>
     *   كشف     : 400 × 60% = 240   → doctor
     *   فتح ملف :  50 ×  0% =   0   → doctor   (100% clinic, FR-64)
     *   ------------------------------------
     *   doctor 240 · clinic 210
     * </pre>
     * The old lump-sum code gave the doctor 60% of 450 = <b>270</b>, i.e. 60% of the file fee — exactly
     * what FR-64 forbids.
     */
    private BigDecimal doctorShareByLine(CompensationAgreement agreement, BigDecimal amount, List<BookingLine> lines) {
        BigDecimal basePct = doctorPct(agreement);
        BigDecimal totalNet =
            lines == null ? BigDecimal.ZERO : lines.stream().map(CompensationAllocatorEx::net).reduce(BigDecimal.ZERO, BigDecimal::add);

        // Nothing to allocate against (no lines, or a fully-discounted bill): fall back to the base rate.
        if (lines == null || lines.isEmpty() || totalNet.compareTo(BigDecimal.ZERO) == 0) {
            return pctOf(amount, basePct);
        }

        BigDecimal doctorShare = BigDecimal.ZERO;
        for (BookingLine line : lines) {
            BigDecimal lineNet = net(line);
            if (lineNet.compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }
            // This line's slice of the money actually paid (handles partial payments).
            BigDecimal lineAmount = amount.multiply(lineNet).divide(totalNet, MONEY_SCALE, RoundingMode.HALF_UP);
            doctorShare = doctorShare.add(pctOf(lineAmount, doctorPctFor(agreement, kindOf(line))));
        }
        return doctorShare;
    }

    /**
     * The doctor's percentage for one service kind:
     * <ol>
     *   <li>an explicit {@code by_kind} entry wins (FR-18, e.g. {@code {"procedure": 70}});</li>
     *   <li>otherwise FILE_FEE is <b>0%</b> — it must never ride inside the كشف split (FR-64);</li>
     *   <li>otherwise the base {@code doctor_pct}.</li>
     * </ol>
     */
    BigDecimal doctorPctFor(CompensationAgreement agreement, ServiceKind kind) {
        JsonNode byKind = parse(agreement).get("by_kind");
        if (kind != null && byKind != null && byKind.isObject()) {
            // Tolerate "procedure" / "PROCEDURE" / "file_fee" — humans write these by hand.
            String key = kind.name().toLowerCase(Locale.ROOT);
            JsonNode override = byKind.has(key) ? byKind.get(key) : byKind.get(kind.name());
            if (override != null && override.isNumber()) {
                return override.decimalValue();
            }
        }
        if (kind == ServiceKind.FILE_FEE) {
            return FILE_FEE_DEFAULT_DOCTOR_PCT;
        }
        return doctorPct(agreement);
    }

    /** The agreement in force on the visit date: effectiveFrom &lt;= date &lt;= effectiveTo (open-ended ok). */
    public CompensationAgreement effectiveOn(Long clinicId, Long doctorMemberId, LocalDate visitDate) {
        return findEffectiveOn(clinicId, doctorMemberId, visitDate).orElseThrow(() ->
            new BadRequestAlertException(
                "No compensation agreement effective on " + visitDate + " for this doctor",
                "compensation",
                "noagreement"
            )
        );
    }

    public Optional<CompensationAgreement> findEffectiveOn(Long clinicId, Long doctorMemberId, LocalDate date) {
        return pick(compensationRepositoryEx.findByClinic_IdAndDoctorMember_IdOrderByEffectiveFromDesc(clinicId, doctorMemberId), date);
    }

    /** @param newestFirst one doctor's agreements */
    static Optional<CompensationAgreement> pick(List<CompensationAgreement> newestFirst, LocalDate date) {
        return newestFirst
            .stream()
            .filter(a -> a.getEffectiveFrom() != null && !a.getEffectiveFrom().isAfter(date))
            .filter(a -> a.getEffectiveTo() == null || !a.getEffectiveTo().isBefore(date))
            .findFirst();
    }

    /** {@code {"doctor_pct": 60}} — the doctor's default share, before any by_kind override. */
    private BigDecimal doctorPct(CompensationAgreement agreement) {
        JsonNode pct = parse(agreement).get("doctor_pct");
        if (pct == null || !pct.isNumber()) {
            throw new BadRequestAlertException("PERCENTAGE agreement is missing doctor_pct", "compensation", "badparams");
        }
        return pct.decimalValue();
    }

    /** {@code {"rent_per_shift": 500}} — what the doctor owes the clinic per shift. */
    public BigDecimal rentPerShift(CompensationAgreement agreement) {
        JsonNode rent = parse(agreement).get("rent_per_shift");
        if (rent == null || !rent.isNumber()) {
            throw new BadRequestAlertException("SHIFT_RENT agreement is missing rent_per_shift", "compensation", "badparams");
        }
        return rent.decimalValue();
    }

    /** {@code {"monthly": 8000}} for SALARY; HYBRID adds {@code "doctor_pct_above": {"threshold": 20000, "pct": 30}}. */
    public MonthlyTerms monthlyTerms(CompensationAgreement agreement) {
        JsonNode params = parse(agreement);
        BigDecimal monthly = number(params, "monthly");
        if (agreement.getModel() != CompModel.HYBRID) {
            return new MonthlyTerms(monthly, BigDecimal.ZERO, BigDecimal.ZERO);
        }
        JsonNode above = params.path("doctor_pct_above");
        BigDecimal pct = number(above, "pct");
        if (pct.compareTo(HUNDRED) > 0) {
            throw badMonthlyTerms();
        }
        return new MonthlyTerms(monthly, number(above, "threshold"), pct);
    }

    /** @param pct the doctor's percentage of what their visits bring in above {@code threshold} in a month */
    public record MonthlyTerms(BigDecimal monthly, BigDecimal threshold, BigDecimal pct) {}

    /**
     * FR-54: a doctor on a salary doesn't see what visits bring in, unless the owner allows it with
     * {@code "show_per_visit": true}.
     */
    public boolean hidesVisitAmounts(ClinicMember member, LocalDate date) {
        if (member.getRole() != MemberRole.DOCTOR) {
            return false;
        }
        return findEffectiveOn(member.getClinic().getId(), member.getId(), date)
            .filter(a -> a.getModel() == CompModel.SALARY)
            .filter(a -> !parse(a).path("show_per_visit").asBoolean(false))
            .isPresent();
    }

    public static boolean isMonthly(CompModel model) {
        return model == CompModel.SALARY || model == CompModel.HYBRID;
    }

    private static BigDecimal number(JsonNode params, String key) {
        JsonNode value = params.path(key);
        if (!value.isNumber() || value.decimalValue().signum() < 0) {
            throw badMonthlyTerms();
        }
        return value.decimalValue();
    }

    private static BadRequestAlertException badMonthlyTerms() {
        return new BadRequestAlertException("The monthly pay is missing or not valid", "compensation", "badparams");
    }

    private JsonNode parse(CompensationAgreement agreement) {
        try {
            return objectMapper.readTree(agreement.getParamsJson() == null ? "{}" : agreement.getParamsJson());
        } catch (Exception e) {
            throw new BadRequestAlertException("Compensation paramsJson is not valid JSON", "compensation", "badparams");
        }
    }

    private static ServiceKind kindOf(BookingLine line) {
        ServiceItem service = line.getServiceItem();
        return service != null ? service.getKind() : null;
    }

    /** What the patient actually pays for this line: price − discount. */
    private static BigDecimal net(BookingLine line) {
        BigDecimal price = line.getPriceAtTime() != null ? line.getPriceAtTime() : BigDecimal.ZERO;
        BigDecimal discount = line.getDiscount() != null ? line.getDiscount() : BigDecimal.ZERO;
        return price.subtract(discount);
    }

    private static BigDecimal pctOf(BigDecimal amount, BigDecimal pct) {
        return amount.multiply(pct).divide(HUNDRED, MONEY_SCALE, RoundingMode.HALF_UP);
    }
}
