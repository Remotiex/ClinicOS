package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.PaymobCallback;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Custom ({@code Ex}) queries for {@link PaymobCallback}. */
@Repository
public interface PaymobCallbackRepositoryEx extends JpaRepository<PaymobCallback, Long> {
    boolean existsByEventKey(String eventKey);

    /** Callbacks that failed on our side, oldest first. */
    List<PaymobCallback> findTop100ByProcessedAtIsNullAndReceivedAtAfterOrderByIdAsc(Instant since);
}
