package com.remotiex.clinicos.service.ex.dto;

import java.math.BigDecimal;

/**
 * What the web app needs to show Paymob's card form inside our own page, where a card is always saved. On Paymob's
 * hosted page the owner could pay without saving it.
 *
 * @param url Paymob's hosted page for the same order, for app versions that don't have the form
 * @param publicKey made to be seen by browsers
 * @param clientSecret opens this one order, and Paymob ends it after about an hour
 * @param amount what checking the card costs, in EGP
 */
public record PaymobCardFormDtoEx(String url, String publicKey, String clientSecret, BigDecimal amount) {
    /** Without the secret, in case an answer is ever logged. */
    @Override
    public String toString() {
        return "PaymobCardFormDtoEx[amount=" + amount + "]";
    }
}
