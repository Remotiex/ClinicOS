package com.remotiex.clinicos.service.ex;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** The two calls we make to Paymob. It knows nothing about clinics or invoices, and holds no state. */
@Component
public class PaymobClientEx {

    private static final String NOT_AVAILABLE = "NA";

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private final PaymobPropertiesEx paymob;
    private final RestClient http;

    public PaymobClientEx(PaymobPropertiesEx paymob) {
        this.paymob = paymob;
        SimpleClientHttpRequestFactory requests = new SimpleClientHttpRequestFactory();
        requests.setConnectTimeout(Duration.ofSeconds(5));
        requests.setReadTimeout(Duration.ofSeconds(60));
        this.http = RestClient.builder().requestFactory(requests).build();
    }

    /** What to pay, by whom. {@code phone} has its country code and no plus sign. */
    public record Order(BigDecimal amount, String description, String reference, String payerName, String phone) {}

    /** @param paymentKey lets {@link #chargeCard} pay this order; only for an order made with {@link #orderForCharge} */
    public record Intention(String id, String orderId, String clientSecret, String paymentKey) {}

    /** An order the customer pays on Paymob's page, by card or mobile wallet. */
    public Intention orderForCheckout(Order order) {
        return create(
            order,
            Stream.of(paymob.cardIntegrationId(), paymob.walletIntegrationId())
                .filter(id -> id != null)
                .toList()
        );
    }

    /** An order on Paymob's page that takes cards only, because a wallet can't be saved. */
    public Intention orderForSavingCard(Order order) {
        return create(order, List.of(paymob.cardIntegrationId()));
    }

    public Intention orderForCharge(Order order) {
        return create(order, List.of(paymob.motoIntegrationId()));
    }

    /** Paymob's page for an order. */
    public String checkoutUrl(Intention intention) {
        return paymob.checkoutUrl() + "?publicKey=" + encode(paymob.publicKey()) + "&clientSecret=" + encode(intention.clientSecret());
    }

    /**
     * Charges a saved card. Any exception means the result is unknown: the request may have reached Paymob.
     * The payment key is the credential here, so our secret key isn't sent.
     */
    public JsonNode chargeCard(String cardToken, String paymentKey) {
        String answer = http
            .post()
            .uri(paymob.payUrl())
            .contentType(MediaType.APPLICATION_JSON)
            .body(
                JSON.writeValueAsString(Map.of("source", Map.of("identifier", cardToken, "subtype", "TOKEN"), "payment_token", paymentKey))
            )
            .retrieve()
            .body(String.class);
        return JSON.readTree(answer);
    }

    private Intention create(Order order, List<Long> integrations) {
        long cents = order.amount().movePointRight(2).longValueExact();
        String[] names = order.payerName().trim().split("\\s+", 2);
        Map<String, Object> request = Map.of(
            "amount",
            cents,
            "currency",
            "EGP",
            "payment_methods",
            new ArrayList<>(integrations),
            "items",
            List.of(Map.of("name", order.description(), "amount", cents, "description", order.description(), "quantity", 1)),
            "billing_data",
            // Paymob refuses an empty address, and "NA" is its own placeholder.
            Map.ofEntries(
                Map.entry("first_name", names[0]),
                Map.entry("last_name", names.length > 1 ? names[1] : NOT_AVAILABLE),
                Map.entry("email", paymob.billingEmail()),
                Map.entry("phone_number", "+" + order.phone()),
                Map.entry("apartment", NOT_AVAILABLE),
                Map.entry("floor", NOT_AVAILABLE),
                Map.entry("building", NOT_AVAILABLE),
                Map.entry("street", NOT_AVAILABLE),
                Map.entry("city", NOT_AVAILABLE),
                Map.entry("state", NOT_AVAILABLE),
                Map.entry("country", NOT_AVAILABLE)
            ),
            "special_reference",
            order.reference(),
            "notification_url",
            paymob.callbackUrl(),
            "redirection_url",
            paymob.returnUrl()
        );
        String answer = http
            .post()
            .uri(paymob.apiUrl() + "/v1/intention/")
            .header("Authorization", "Token " + paymob.secretKey())
            .contentType(MediaType.APPLICATION_JSON)
            .body(JSON.writeValueAsString(request))
            .retrieve()
            .body(String.class);
        JsonNode created = JSON.readTree(answer);
        String clientSecret = text(created.path("client_secret"));
        if (clientSecret == null) {
            throw new IllegalStateException("Paymob returned no client_secret");
        }
        return new Intention(
            text(created.path("id")),
            text(created.path("intention_order_id")),
            clientSecret,
            text(created.path("payment_keys").path(0).path("key"))
        );
    }

    static String text(JsonNode node) {
        return node.isMissingNode() || node.isNull() || !node.isValueNode() || node.asString().isBlank() ? null : node.asString();
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
