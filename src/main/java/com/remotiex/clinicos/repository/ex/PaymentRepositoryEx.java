package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.Payment;
import java.math.BigDecimal;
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
}
