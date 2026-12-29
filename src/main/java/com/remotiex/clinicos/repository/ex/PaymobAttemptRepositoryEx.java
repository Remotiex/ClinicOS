package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.PaymobAttempt;
import com.remotiex.clinicos.domain.enumeration.PaymobPurpose;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Custom ({@code Ex}) queries for {@link PaymobAttempt}. Lock the subscription before reading an attempt to change
 * it. The locking ones read the latest committed state.
 */
@Repository
public interface PaymobAttemptRepositoryEx extends JpaRepository<PaymobAttempt, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from PaymobAttempt a where a.id = :id")
    Optional<PaymobAttempt> lock(@Param("id") Long id);

    /** Every charge of a saved card for one invoice, newest first. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<PaymobAttempt> findByInvoice_IdAndPurposeOrderByIdDesc(Long invoiceId, PaymobPurpose purpose);

    /** Charges of a saved card that Paymob hasn't confirmed and the team doesn't know about. */
    @Query(
        "select a.id from PaymobAttempt a where a.status = com.remotiex.clinicos.domain.enumeration.PaymobStatus.PENDING " +
            "and a.purpose = com.remotiex.clinicos.domain.enumeration.PaymobPurpose.CARD_CHARGE " +
            "and a.reportedAt is null and a.startedAt < :before order by a.id"
    )
    List<Long> unreported(@Param("before") Instant before);

    @Query("select a.subscription.clinic.id from PaymobAttempt a where a.id = :id")
    Optional<Long> clinicOf(@Param("id") Long id);

    Optional<PaymobAttempt> findOneByReference(String reference);

    Optional<PaymobAttempt> findFirstByPaymobTransactionIdOrderByIdDesc(String transactionId);

    Optional<PaymobAttempt> findFirstByPaymobIntentionIdOrderByIdDesc(String intentionId);

    Optional<PaymobAttempt> findFirstByPaymobOrderIdOrderByIdDesc(String orderId);

    boolean existsByPaymobTransactionId(String transactionId);

    Optional<PaymobAttempt> findFirstBySubscription_IdOrderByIdDesc(Long subscriptionId);

    List<PaymobAttempt> findTop30BySubscription_IdOrderByIdDesc(Long subscriptionId);
}
