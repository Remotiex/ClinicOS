package com.remotiex.clinicos.domain.enumeration;

/**
 * CARD and WALLET come from Paymob, never from a person.
 */
public enum SubscriptionPaymentMethod {
    INSTAPAY,
    CASH,
    BANK_TRANSFER,
    CARD,
    WALLET,
}
