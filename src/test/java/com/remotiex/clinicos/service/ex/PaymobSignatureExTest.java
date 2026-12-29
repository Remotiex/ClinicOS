package com.remotiex.clinicos.service.ex;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** The signed texts are the examples in Paymob's own documentation. */
class PaymobSignatureExTest {

    private static final JsonNode TRANSACTION = json(
        """
        {"amount_cents":100000,"created_at":"2024-06-13T11:33:44.592345","currency":"EGP","error_occured":false,
        "has_parent_transaction":false,"id":192036465,"integration_id":4097558,"is_3d_secure":true,"is_auth":false,
        "is_capture":false,"is_refunded":false,"is_standalone_payment":true,"is_voided":false,"order":{"id":217503754},
        "owner":302852,"pending":false,"source_data":{"pan":"2346","sub_type":"MasterCard","type":"card"},"success":true}"""
    );

    private static final JsonNode CARD = json(
        """
        {"id":17233884,"token":"0c045bd5330aa3d666d72830d4bcf0e60e10902df9fb2340af978bbf","masked_pan":"xxxx-xxxx-xxxx-2346",
        "merchant_id":164295,"card_subtype":"MasterCard","created_at":"2026-11-16T10:44:52.523591",
        "email":"example.test@example.com","order_id":"655608785"}"""
    );

    @Test
    void signsTheFieldsOfATransactionInPaymobsOrder() {
        assertThat(PaymobSignatureEx.signedText(false, TRANSACTION)).isEqualTo(
            "1000002024-06-13T11:33:44.592345EGPfalsefalse1920364654097558truefalsefalsefalsetruefalse217503754302852false" +
                "2346MasterCardcardtrue"
        );
    }

    @Test
    void signsTheFieldsOfACardInPaymobsOrder() {
        assertThat(PaymobSignatureEx.signedText(true, CARD)).isEqualTo(
            "MasterCard2026-11-16T10:44:52.523591example.test@example.com17233884xxxx-xxxx-xxxx-2346164295655608785" +
                "0c045bd5330aa3d666d72830d4bcf0e60e10902df9fb2340af978bbf"
        );
    }

    @Test
    void acceptsOnlyTheRightSignature() {
        String signature = PaymobSignatureEx.sign("secret", PaymobSignatureEx.signedText(false, TRANSACTION));
        assertThat(signature).hasSize(128);
        assertThat(PaymobSignatureEx.valid("secret", false, TRANSACTION, signature.toUpperCase())).isTrue();
        assertThat(PaymobSignatureEx.valid("another", false, TRANSACTION, signature)).isFalse();
        assertThat(PaymobSignatureEx.valid("secret", true, TRANSACTION, signature)).isFalse();
        assertThat(PaymobSignatureEx.valid("secret", false, TRANSACTION, null)).isFalse();
        assertThat(PaymobSignatureEx.valid("secret", false, TRANSACTION, "")).isFalse();
    }

    private static JsonNode json(String text) {
        return JsonMapper.builder().build().readTree(text);
    }
}
