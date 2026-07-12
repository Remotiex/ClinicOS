package com.remotiex.clinicos.service.ex;

import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Runs an action after the current transaction commits (or immediately if none is active).
 *
 * <p>Used for Elasticsearch indexing: the generated {@code searchRepository.index()} is {@code @Async}
 * and re-fetches the entity by id, so it must run only once the row is committed and visible.
 */
@Component
public class AfterCommitExecutorEx {

    public void run(Runnable action) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        action.run();
                    }
                }
            );
        } else {
            action.run();
        }
    }
}
