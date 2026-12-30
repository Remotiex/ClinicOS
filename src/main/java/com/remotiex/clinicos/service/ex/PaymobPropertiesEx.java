package com.remotiex.clinicos.service.ex;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Our Paymob account, which clinics pay their ClinicOS subscription to. Without a secret key online payment is off;
 * with one, everything but the wallet is needed and a missing value stops the start.
 *
 * @param cardKey 32 random bytes in base64 that encrypt saved card tokens. Changing it loses the saved cards.
 * @param cardIntegrationId the integration where the customer types a card (3-D Secure)
 * @param motoIntegrationId the integration that charges a saved card without the customer
 * @param walletIntegrationId mobile wallets, optional
 * @param callbackUrl where Paymob reports to: this server's {@code /api/ex/public/paymob/callback}
 * @param returnUrl where the customer's browser goes afterwards: the web app's {@code /subscription}
 * @param billingEmail sent for every customer, because owners sign up without an email and Paymob needs a real one
 * @param liveChargeClinicIds outside production, the only clinics whose saved card may be charged with a live key
 */
@ConfigurationProperties("paymob")
public record PaymobPropertiesEx(
    String secretKey,
    String publicKey,
    String hmacSecret,
    String cardKey,
    Long cardIntegrationId,
    Long motoIntegrationId,
    Long walletIntegrationId,
    String callbackUrl,
    String returnUrl,
    String billingEmail,
    @DefaultValue List<Long> liveChargeClinicIds,
    @DefaultValue("https://accept.paymob.com") String apiUrl,
    @DefaultValue("https://accept.paymobsolutions.com/api/acceptance/payments/pay") String payUrl,
    @DefaultValue("https://accept.paymob.com/unifiedcheckout/") String checkoutUrl
) {
    public PaymobPropertiesEx {
        if (!blank(secretKey)) {
            Map<String, Object> needed = new LinkedHashMap<>();
            needed.put("public-key", publicKey);
            needed.put("hmac-secret", hmacSecret);
            needed.put("card-key", cardKey);
            needed.put("card-integration-id", cardIntegrationId);
            needed.put("moto-integration-id", motoIntegrationId);
            needed.put("callback-url", callbackUrl);
            needed.put("return-url", returnUrl);
            needed.put("billing-email", billingEmail);
            List<String> missing = needed
                .entrySet()
                .stream()
                .filter(e -> blank(e.getValue()))
                .map(Map.Entry::getKey)
                .toList();
            if (!missing.isEmpty()) {
                throw new IllegalStateException("paymob.secret-key is set, but these are missing: paymob." + missing);
            }
        }
    }

    public boolean enabled() {
        return !blank(secretKey);
    }

    /** Real money moves with this key. */
    public boolean live() {
        return enabled() && secretKey.contains("_live_");
    }

    /** A live key moves real money, so test and staging servers charge only the clinics that are listed for it. */
    public boolean mayCharge(boolean production, Long clinicId) {
        return enabled() && (production || !live() || liveChargeClinicIds.contains(clinicId));
    }

    private static boolean blank(Object value) {
        return value == null || value.toString().isBlank();
    }

    /** Without the secrets, in case the settings are ever logged. */
    @Override
    public String toString() {
        return "PaymobPropertiesEx[enabled=" + enabled() + ", live=" + live() + "]";
    }
}
