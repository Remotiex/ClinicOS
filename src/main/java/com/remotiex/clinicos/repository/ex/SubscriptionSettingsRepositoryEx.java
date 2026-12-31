package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.SubscriptionSettings;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/** Custom ({@code Ex}) queries for {@link SubscriptionSettings}. A migration adds the only row. */
@Repository
public interface SubscriptionSettingsRepositoryEx extends JpaRepository<SubscriptionSettings, Long> {
    @Query("select s from SubscriptionSettings s where s.id = 1")
    SubscriptionSettings current();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from SubscriptionSettings s where s.id = 1")
    SubscriptionSettings lock();
}
