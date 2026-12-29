package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.PaymobAttempt;
import com.remotiex.clinicos.domain.PaymobCallback;
import com.remotiex.clinicos.domain.enumeration.SubscriptionPaymentMethod;
import com.remotiex.clinicos.repository.ex.PaymobAttemptRepositoryEx;
import com.remotiex.clinicos.repository.ex.PaymobCallbackRepositoryEx;
import com.remotiex.clinicos.service.ex.PaymobServiceEx.Outcome;
import com.remotiex.clinicos.service.ex.PaymobServiceEx.Result;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.function.Function;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

/**
 * What Paymob reports to our server: the result of a payment ({@code TRANSACTION}) and a card to keep ({@code TOKEN}).
 * This, not the customer's browser coming back, is what marks an invoice paid.
 *
 * <p>Checked, stored, then acted on. Paymob may send the same thing twice, late or out of order. Something that fails
 * here is answered with 200 all the same, because it is stored and the hourly job tries it again.
 */
@Service
public class PaymobCallbackServiceEx {

    private static final Logger LOG = LoggerFactory.getLogger(PaymobCallbackServiceEx.class);

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private static final Duration RETRY_FOR = Duration.ofDays(7);

    private static final String CARD = "TOKEN";
    private static final String TRANSACTION = "TRANSACTION";

    private final PaymobPropertiesEx properties;
    private final PaymobServiceEx paymob;
    private final PaymobCallbackRepositoryEx callbacks;
    private final PaymobAttemptRepositoryEx attempts;
    private final CardTokenCipherEx cipher;

    public PaymobCallbackServiceEx(
        PaymobPropertiesEx properties,
        PaymobServiceEx paymob,
        PaymobCallbackRepositoryEx callbacks,
        PaymobAttemptRepositoryEx attempts,
        CardTokenCipherEx cipher
    ) {
        this.properties = properties;
        this.paymob = paymob;
        this.callbacks = callbacks;
        this.attempts = attempts;
        this.cipher = cipher;
    }

    public void receive(String body, String signature) {
        if (!properties.enabled()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        JsonNode callback = parse(body);
        String type = callback.path("type").asString("");
        JsonNode obj = callback.path("obj");
        if (!(CARD.equals(type) || TRANSACTION.equals(type)) || !obj.isObject()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown callback");
        }
        if (!PaymobSignatureEx.valid(properties.hmacSecret(), CARD.equals(type), obj, signature)) {
            LOG.warn("Refused a Paymob callback with a wrong signature");
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        String key = eventKey(type, obj);
        if (callbacks.existsByEventKey(key)) {
            return;
        }
        if (CARD.equals(type)) {
            ((ObjectNode) obj).put("token", cipher.encrypt(obj.path("token").asString()));
        }
        PaymobCallback stored;
        try {
            stored = callbacks.saveAndFlush(
                new PaymobCallback().eventKey(key).payload(JSON.writeValueAsString(callback)).receivedAt(Instant.now())
            );
        } catch (DataIntegrityViolationException e) {
            // The same callback, sent twice at once.
            return;
        }
        process(stored);
    }

    public void retryFailed() {
        if (properties.enabled()) {
            callbacks.findTop100ByProcessedAtIsNullAndReceivedAtAfterOrderByIdAsc(Instant.now().minus(RETRY_FOR)).forEach(this::process);
        }
    }

    private void process(PaymobCallback stored) {
        try {
            JsonNode callback = JSON.readTree(stored.getPayload());
            JsonNode obj = callback.path("obj");
            boolean card = CARD.equals(callback.path("type").asString());
            Optional<PaymobAttempt> attempt = card ? attemptOfCard(obj) : attemptOfTransaction(obj);
            if (attempt.isEmpty()) {
                LOG.error("Paymob callback {} belongs to no payment of ours", stored.getEventKey());
                stored.setError("No such payment");
            } else if (card) {
                paymob.cardSaved(attempt.orElseThrow().getId(), cipher.decrypt(text(obj, "token")), text(obj, "masked_pan"), brand(obj));
                stored.setError(null);
            } else {
                paymob.settle(attempt.orElseThrow().getId(), result(obj));
                stored.setError(null);
            }
            stored.setProcessedAt(Instant.now());
        } catch (RuntimeException e) {
            LOG.error("Paymob callback {} failed, the hourly job will try it again", stored.getEventKey(), e);
            stored.setError(PaymobServiceEx.shorten(e.toString()));
        }
        callbacks.save(stored);
    }

    /** A refund is a transaction of its own that names the payment it gives back. */
    private Optional<PaymobAttempt> attemptOfTransaction(JsonNode obj) {
        JsonNode parent = obj.path("parent_transaction");
        return find(text(parent.isObject() ? parent.path("id") : parent), attempts::findFirstByPaymobTransactionIdOrderByIdDesc)
            .or(() -> find(text(obj, "id"), attempts::findFirstByPaymobTransactionIdOrderByIdDesc))
            .or(() -> find(text(obj.path("order").path("merchant_order_id")), attempts::findOneByReference))
            .or(() -> find(text(obj.path("payment_key_claims").path("extra").path("merchant_order_id")), attempts::findOneByReference))
            .or(() -> find(text(obj.path("order").path("id")), attempts::findFirstByPaymobOrderIdOrderByIdDesc));
    }

    private Optional<PaymobAttempt> attemptOfCard(JsonNode obj) {
        return find(text(obj, "next_payment_intention"), attempts::findFirstByPaymobIntentionIdOrderByIdDesc).or(() ->
            find(text(obj, "order_id"), attempts::findFirstByPaymobOrderIdOrderByIdDesc)
        );
    }

    private static Optional<PaymobAttempt> find(String key, Function<String, Optional<PaymobAttempt>> by) {
        return key == null ? Optional.empty() : by.apply(key);
    }

    /** With the outcome: one transaction can be reported as pending first and as paid later. */
    private static String eventKey(String type, JsonNode obj) {
        String id = text(obj, "id");
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Callback without an id");
        }
        return CARD.equals(type)
            ? type + ":" + id
            : type + ":" + id + ":" + outcome(obj) + ":" + obj.path("refunded_amount_cents").asLong(0);
    }

    private static Result result(JsonNode obj) {
        Outcome outcome = outcome(obj);
        // A refund's own transaction carries what was given back as its amount; a refunded payment has a field for it.
        boolean refundedPayment = outcome == Outcome.REFUNDED && !reversal(obj) && obj.path("refunded_amount_cents").asLong(0) > 0;
        long cents = obj.path(refundedPayment ? "refunded_amount_cents" : "amount_cents").asLong(0);
        boolean wallet = "wallet".equalsIgnoreCase(text(obj.path("source_data").path("type")));
        return new Result(
            outcome,
            text(obj, "id"),
            BigDecimal.valueOf(cents, 2),
            text(obj, "currency"),
            wallet ? SubscriptionPaymentMethod.WALLET : SubscriptionPaymentMethod.CARD,
            outcome == Outcome.DECLINED ? Result.declineReason(obj.path("data")) : null
        );
    }

    /** {@code success} alone isn't enough: it is also true for a refund that worked. */
    private static Outcome outcome(JsonNode obj) {
        boolean pending = flag(obj, "pending");
        boolean success = flag(obj, "success") && !flag(obj, "error_occured");
        if (reversal(obj)) {
            return success && !pending ? Outcome.REFUNDED : Outcome.OTHER;
        }
        if (flag(obj, "is_refunded") || flag(obj, "is_voided")) {
            return Outcome.REFUNDED;
        }
        return pending ? Outcome.PENDING : success ? Outcome.SUCCEEDED : Outcome.DECLINED;
    }

    /** The refund or void itself, not the payment it belongs to. */
    private static boolean reversal(JsonNode obj) {
        return flag(obj, "is_refund") || flag(obj, "is_void");
    }

    private static boolean flag(JsonNode obj, String field) {
        return obj.path(field).asBoolean(false);
    }

    private static String brand(JsonNode obj) {
        String brand = text(obj, "card_subtype");
        return brand == null || brand.length() <= 30 ? brand : brand.substring(0, 30);
    }

    private static String text(JsonNode obj, String field) {
        return text(obj.path(field));
    }

    private static String text(JsonNode node) {
        return PaymobClientEx.text(node);
    }

    private static JsonNode parse(String body) {
        try {
            return JSON.readTree(body);
        } catch (JacksonException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Not JSON", e);
        }
    }
}
