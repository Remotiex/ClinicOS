package com.remotiex.clinicos.service.ex;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.remotiex.clinicos.service.ex.PaymobClientEx.Intention;
import com.remotiex.clinicos.service.ex.PaymobClientEx.Order;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** What really goes over the wire, against a small server in place of Paymob. */
class PaymobClientExTest {

    private static final Order ORDER = new Order(
        new BigDecimal("568.86"),
        "ClinicOS SUB-7",
        "clinicos-ref",
        "Mona Adel Samy",
        "201000000001"
    );

    private HttpServer server;
    private PaymobPropertiesEx properties;
    private PaymobClientEx client;
    private String answer;
    private int status = 200;
    private JsonNode received;
    private String authorization;

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            received = JsonMapper.builder().build().readTree(exchange.getRequestBody().readAllBytes());
            authorization = exchange.getRequestHeaders().getFirst("Authorization");
            byte[] body = answer.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        String url = "http://127.0.0.1:" + server.getAddress().getPort();
        properties = settings("test-key", url);
        client = new PaymobClientEx(properties);
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    static PaymobPropertiesEx settings(String secretKey, String url) {
        return new PaymobPropertiesEx(
            secretKey,
            "public+key",
            "hmac",
            "MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=",
            11L,
            22L,
            33L,
            "https://api.test/callback",
            "https://app.test/subscription",
            "billing@app.test",
            List.of(),
            url,
            url + "/pay",
            url + "/checkout/"
        );
    }

    @Test
    void createsAnOrderForPaymobsPage() {
        answer = "{\"id\":\"pi_1\",\"intention_order_id\":987,\"client_secret\":\"cs 1\",\"payment_keys\":[{\"key\":\"pk\"}]}";
        Intention intention = client.orderForCheckout(ORDER);
        assertThat(intention).isEqualTo(new Intention("pi_1", "987", "cs 1", "pk"));
        assertThat(client.checkoutUrl(intention)).endsWith("/checkout/?publicKey=public%2Bkey&clientSecret=cs+1");
        assertThat(authorization).isEqualTo("Token test-key");
        assertThat(received.path("amount").asLong()).isEqualTo(56886);
        assertThat(received.path("currency").asString()).isEqualTo("EGP");
        assertThat(received.path("payment_methods").toString()).isEqualTo("[11,33]");
        assertThat(received.path("special_reference").asString()).isEqualTo("clinicos-ref");
        assertThat(received.path("notification_url").asString()).isEqualTo("https://api.test/callback");
        assertThat(received.path("redirection_url").asString()).isEqualTo("https://app.test/subscription");
        JsonNode payer = received.path("billing_data");
        assertThat(payer.path("first_name").asString()).isEqualTo("Mona");
        assertThat(payer.path("last_name").asString()).isEqualTo("Adel Samy");
        assertThat(payer.path("email").asString()).isEqualTo("billing@app.test");
        assertThat(payer.path("phone_number").asString()).isEqualTo("+201000000001");
    }

    @Test
    void savingACardTakesNoWalletAndChargingUsesTheOtherIntegration() {
        answer = "{\"client_secret\":\"cs\"}";
        client.orderForSavingCard(ORDER);
        assertThat(received.path("payment_methods").toString()).isEqualTo("[11]");
        client.orderForCharge(ORDER);
        assertThat(received.path("payment_methods").toString()).isEqualTo("[22]");
    }

    @Test
    void chargesACardWithoutSendingTheSecretKey() {
        answer = "{\"id\":5,\"success\":true}";
        assertThat(client.chargeCard("card-token", "payment-key").path("id").asLong()).isEqualTo(5);
        assertThat(received.path("source").path("identifier").asString()).isEqualTo("card-token");
        assertThat(received.path("source").path("subtype").asString()).isEqualTo("TOKEN");
        assertThat(received.path("payment_token").asString()).isEqualTo("payment-key");
        assertThat(authorization).isNull();
    }

    @Test
    void anErrorOrAnUnreadableAnswerIsAnException() {
        answer = "<html>";
        assertThatThrownBy(() -> client.chargeCard("t", "k")).isInstanceOf(RuntimeException.class);
        status = 500;
        assertThatThrownBy(() -> client.orderForCharge(ORDER)).isInstanceOf(RuntimeException.class);
        status = 200;
        answer = "{}";
        assertThatThrownBy(() -> client.orderForCharge(ORDER)).hasMessageContaining("client_secret");
    }

    @Test
    void aKeyWithoutTheOtherSettingsStopsTheStart() {
        assertThatThrownBy(() -> new PaymobPropertiesEx("key", "p", null, "k", 1L, null, null, "c", "r", "b", List.of(), "", "", ""))
            .hasMessageContaining("hmac-secret")
            .hasMessageContaining("moto-integration-id")
            .hasMessageNotContaining("wallet");
        assertThat(
            new PaymobPropertiesEx("", null, null, null, null, null, null, null, null, null, List.of(), "", "", "").enabled()
        ).isFalse();
        assertThat(properties.toString()).doesNotContain("test-key", "hmac");
        assertThat(settings("egy_sk_live_x", "").live()).isTrue();
        assertThat(properties.live()).isFalse();
    }

    @Test
    void outsideProductionALiveKeyChargesNobody() {
        assertThat(settings("egy_sk_live_x", "").mayCharge(false, 5L)).isFalse();
        assertThat(settings("egy_sk_live_x", "").mayCharge(true, 5L)).isTrue();
        assertThat(settings("egy_sk_test_x", "").mayCharge(false, 5L)).isTrue();
        assertThat(settings("", "").mayCharge(true, 5L)).isFalse();
    }

    @Test
    void cardTokensAreEncryptedDifferentlyEachTime() {
        CardTokenCipherEx cipher = new CardTokenCipherEx(properties);
        String stored = cipher.encrypt("card-token");
        assertThat(stored).doesNotContain("card-token").isNotEqualTo(cipher.encrypt("card-token"));
        assertThat(cipher.decrypt(stored)).isEqualTo("card-token");
        String tampered = (stored.charAt(0) == 'A' ? 'B' : 'A') + stored.substring(1);
        assertThatThrownBy(() -> cipher.decrypt(tampered)).isInstanceOf(IllegalStateException.class);
    }
}
