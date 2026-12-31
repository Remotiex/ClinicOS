package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.SubscriptionInvoice;
import com.remotiex.clinicos.domain.enumeration.SubscriptionInvoiceKind;
import com.remotiex.clinicos.domain.enumeration.SubscriptionInvoiceStatus;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

/** Custom ({@code Ex}) queries for {@link SubscriptionInvoice}. The locking ones read the latest committed state. */
@Repository
public interface SubscriptionInvoiceRepositoryEx extends JpaRepository<SubscriptionInvoice, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<SubscriptionInvoice> findOneBySubscription_IdAndKindAndStatus(
        Long subscriptionId,
        SubscriptionInvoiceKind kind,
        SubscriptionInvoiceStatus status
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<SubscriptionInvoice> findOneByIdAndSubscription_Id(Long id, Long subscriptionId);

    boolean existsBySubscription_IdAndStatus(Long subscriptionId, SubscriptionInvoiceStatus status);

    List<SubscriptionInvoice> findBySubscription_IdOrderByIdDesc(Long subscriptionId);
}
