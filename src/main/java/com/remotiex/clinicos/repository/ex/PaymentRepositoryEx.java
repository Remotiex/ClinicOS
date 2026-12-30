package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.Payment;
import com.remotiex.clinicos.domain.enumeration.PaymentMethod;
import com.remotiex.clinicos.repository.ex.BookingLineRepositoryEx.BookingTotal;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentRepositoryEx extends JpaRepository<Payment, Long> {
    Optional<Payment> findOneByIdAndClinic_Id(Long id, Long clinicId);

    /** Offline idempotency: the same clientId must never post twice. */
    Optional<Payment> findOneByClientId(UUID clientId);

    List<Payment> findByBooking_IdOrderByIdAsc(Long bookingId);

    /** What has actually been collected for a visit (edits/voids are reflected in Payment.amount). */
    @Query("select coalesce(sum(p.amount), 0) from Payment p where p.booking.id = :bookingId")
    BigDecimal totalPaidForBooking(@Param("bookingId") Long bookingId);

    /** What each visit in a shift has paid. A visit without payments has no row. */
    @Query(
        "select p.booking.id as bookingId, sum(p.amount) as total from Payment p " +
            "where p.clinic.id = :clinicId and p.booking.shiftInstance.id = :shiftInstanceId group by p.booking.id"
    )
    List<BookingTotal> totalsPaidInShift(@Param("clinicId") Long clinicId, @Param("shiftInstanceId") Long shiftInstanceId);

    // --- Owner dashboard (F1: FR-51) — bucketed by shiftInstance.date (already clinic-local) ---

    /** Per-doctor daily gross collected (100% of the visit's money, before the clinic/doctor split). */
    @Query(
        "select p.booking.shiftInstance.doctorMember.id as doctorMemberId, p.booking.shiftInstance.date as date, " +
            "coalesce(sum(p.amount), 0) as total from Payment p " +
            "where p.clinic.id = :clinicId and p.booking.shiftInstance.date between :from and :to " +
            "and p.booking.shiftInstance.doctorMember is not null " +
            "group by p.booking.shiftInstance.doctorMember.id, p.booking.shiftInstance.date"
    )
    List<DoctorDayTotal> grossByDoctorAndDate(@Param("clinicId") Long clinicId, @Param("from") LocalDate from, @Param("to") LocalDate to);

    /** Collection mix by method (cash vs. Instapay/wallet/card) — stands in for the not-yet-built prepaid split. */
    @Query(
        "select p.method as method, coalesce(sum(p.amount), 0) as total from Payment p " +
            "where p.clinic.id = :clinicId and p.booking.shiftInstance.date between :from and :to " +
            "group by p.method"
    )
    List<MethodTotal> totalsByMethodInPeriod(@Param("clinicId") Long clinicId, @Param("from") LocalDate from, @Param("to") LocalDate to);

    interface DoctorDayTotal {
        Long getDoctorMemberId();
        LocalDate getDate();
        BigDecimal getTotal();
    }

    interface MethodTotal {
        PaymentMethod getMethod();
        BigDecimal getTotal();
    }
}
