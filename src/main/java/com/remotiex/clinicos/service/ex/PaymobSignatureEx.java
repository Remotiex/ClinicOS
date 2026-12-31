package com.remotiex.clinicos.service.ex;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Locale;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import tools.jackson.databind.JsonNode;

/**
 * Proves that a callback comes from Paymob: HMAC-SHA512 over some of its fields, glued together in this order. The
 * signature itself is in the address, as {@code ?hmac=}. A card callback signs other fields than a transaction.
 */
final class PaymobSignatureEx {

    private static final String[] TRANSACTION = {
        "amount_cents",
        "created_at",
        "currency",
        "error_occured",
        "has_parent_transaction",
        "id",
        "integration_id",
        "is_3d_secure",
        "is_auth",
        "is_capture",
        "is_refunded",
        "is_standalone_payment",
        "is_voided",
        "order.id",
        "owner",
        "pending",
        "source_data.pan",
        "source_data.sub_type",
        "source_data.type",
        "success",
    };

    private static final String[] CARD = { "card_subtype", "created_at", "email", "id", "masked_pan", "merchant_id", "order_id", "token" };

    private PaymobSignatureEx() {}

    static boolean valid(String secret, boolean card, JsonNode obj, String signature) {
        if (signature == null || signature.isBlank()) {
            return false;
        }
        byte[] expected = sign(secret, signedText(card, obj)).getBytes(StandardCharsets.US_ASCII);
        return MessageDigest.isEqual(expected, signature.trim().toLowerCase(Locale.ROOT).getBytes(StandardCharsets.US_ASCII));
    }

    static String signedText(boolean card, JsonNode obj) {
        StringBuilder text = new StringBuilder();
        for (String path : card ? CARD : TRANSACTION) {
            JsonNode value = obj;
            for (String step : path.split("\\.")) {
                value = value.path(step);
            }
            if (value.isValueNode() && !value.isNull()) {
                text.append(value.asString());
            }
        }
        return text.toString();
    }

    static String sign(String secret, String text) {
        try {
            Mac mac = Mac.getInstance("HmacSHA512");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
            return HexFormat.of().formatHex(mac.doFinal(text.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
