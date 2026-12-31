package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.SubscriptionPayment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Custom ({@code Ex}) queries for {@link SubscriptionPayment}. */
@Repository
public interface SubscriptionPaymentRepositoryEx extends JpaRepository<SubscriptionPayment, Long> {
    List<SubscriptionPayment> findByInvoice_Subscription_Id(Long subscriptionId);
}
