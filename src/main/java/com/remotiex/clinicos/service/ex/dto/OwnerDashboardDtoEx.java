package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.PaymentMethod;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * The owner's clinic P&amp;L layer (FR-22, FR-51) — today/period revenue, visits, no-show rate, a
 * per-doctor daily trend, shift rents due, the payment-method mix, day-close discrepancies, override
 * activity, and complaint counts per receptionist (FR-58). OWNER-only; read entirely off the ledger
 * and booking tables that {@code PaymentServiceEx}/{@code DayCloseServiceEx}/{@code ComplaintServiceEx}
 * already write correctly — this DTO adds no new writes.
 */
public record OwnerDashboardDtoEx(
    LocalDate from,
    LocalDate to,
    BigDecimal clinicRevenue,
    /** Doctors' salaries for the months that ended in the period. Not deducted from {@code clinicRevenue}. */
    BigDecimal salaries,
    long visits,
    long noShows,
    BigDecimal noShowRate,
    List<DoctorSeriesDtoEx> byDoctor,
    List<RentDueDtoEx> rentsDue,
    List<MethodTotalDtoEx> collectionByMethod,
    List<DayCloseDiscrepancyDtoEx> dayCloseDiscrepancies,
    long overrideCount,
    long pendingComplaints,
    List<ReceptionistComplaintCountDtoEx> complaintsByReceptionist
) {
    /** One doctor's daily trend across the period — dense, zero-filled for days with no activity. */
    public record DoctorSeriesDtoEx(Long doctorMemberId, String doctorName, List<DayPointDtoEx> days) {}

    public record DayPointDtoEx(LocalDate date, long visits, BigDecimal gross, BigDecimal clinicShare) {}

    /** Standing DOCTOR_PAYABLE balance for a SHIFT_RENT doctor — NOT period-filtered (it's "owed now"). */
    public record RentDueDtoEx(Long doctorMemberId, String doctorName, BigDecimal balance) {}

    public record MethodTotalDtoEx(PaymentMethod method, BigDecimal total) {}

    public record DayCloseDiscrepancyDtoEx(LocalDate date, BigDecimal expectedCash, BigDecimal countedCash, BigDecimal discrepancy) {}

    public record ReceptionistComplaintCountDtoEx(Long userProfileId, String fullName, long complaintCount) {}
}
