package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.ClinicMessage;

/**
 * Outbound message transport. The SMS aggregator hasn't been picked yet, so today the only
 * implementation logs and marks the message QUEUED ({@link LoggingMessageSenderEx}).
 *
 * <p>The point of this seam: receipts are <b>system-sent, never tap-to-send</b> (FR-56) — the
 * receptionist is the audited party and must not be able to choose whether a receipt goes out. That
 * control is enforced <i>now</i>, in the payment path; swapping in a real aggregator later is a new
 * implementation of this interface and touches nothing else.
 */
public interface MessageSenderEx {
    /**
     * Deliver the message and update its {@code status}, {@code sentAt} and cost in place. Implementations must not throw
     * for a transient failure — mark the message FAILED and let it be retried, so a delivery problem can
     * never roll back a recorded payment.
     */
    void send(ClinicMessage message);
}
