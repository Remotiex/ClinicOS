package com.remotiex.clinicos.domain.enumeration;

/**
 * NOT_SENT: nothing was asked of the card, so nothing can have been charged.
 */
public enum PaymobStatus {
    PENDING,
    SUCCEEDED,
    DECLINED,
    NOT_SENT,
    REFUNDED,
}
