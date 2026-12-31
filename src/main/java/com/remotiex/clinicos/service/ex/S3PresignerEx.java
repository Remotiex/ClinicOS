package com.remotiex.clinicos.service.ex;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Makes links that allow one request to one S3 object for a short time (AWS Signature Version 4, in the query).
 * Written out because the generated {@code pom.xml} has no AWS library, and this is all we need of one.
 */
final class S3PresignerEx {

    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC);
    private static final String ALGORITHM = "AWS4-HMAC-SHA256";

    private S3PresignerEx() {}

    /** @param sessionToken for temporary credentials, else null */
    record Credentials(String accessKeyId, String secretAccessKey, String sessionToken) {}

    /** @param headers what the request must send exactly like this, besides the host */
    static String presign(
        Credentials credentials,
        String region,
        String method,
        URI object,
        Map<String, String> headers,
        Instant now,
        Duration validFor
    ) {
        String timestamp = TIMESTAMP.format(now);
        String scope = timestamp.substring(0, 8) + "/" + region + "/s3/aws4_request";

        TreeMap<String, String> signedHeaders = new TreeMap<>();
        headers.forEach((name, value) -> signedHeaders.put(name.toLowerCase(Locale.ROOT), value.trim()));
        signedHeaders.put("host", object.getRawAuthority());
        String headerNames = String.join(";", signedHeaders.keySet());

        TreeMap<String, String> query = new TreeMap<>();
        query.put("X-Amz-Algorithm", ALGORITHM);
        query.put("X-Amz-Credential", credentials.accessKeyId() + "/" + scope);
        query.put("X-Amz-Date", timestamp);
        query.put("X-Amz-Expires", String.valueOf(validFor.toSeconds()));
        query.put("X-Amz-SignedHeaders", headerNames);
        if (credentials.sessionToken() != null) {
            query.put("X-Amz-Security-Token", credentials.sessionToken());
        }
        String queryString = query
            .entrySet()
            .stream()
            .map(e -> encode(e.getKey()) + "=" + encode(e.getValue()))
            .collect(Collectors.joining("&"));

        String request = String.join(
            "\n",
            method,
            object.getRawPath(),
            queryString,
            signedHeaders
                .entrySet()
                .stream()
                .map(e -> e.getKey() + ":" + e.getValue() + "\n")
                .collect(Collectors.joining()),
            headerNames,
            "UNSIGNED-PAYLOAD"
        );
        String toSign = String.join("\n", ALGORITHM, timestamp, scope, sha256(request));

        byte[] key = ("AWS4" + credentials.secretAccessKey()).getBytes(StandardCharsets.UTF_8);
        for (String part : scope.split("/")) {
            key = hmac(key, part);
        }
        return object + "?" + queryString + "&X-Amz-Signature=" + HexFormat.of().formatHex(hmac(key, toSign));
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20").replace("*", "%2A").replace("%7E", "~");
    }

    private static String sha256(String text) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    private static byte[] hmac(byte[] key, String text) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key, "HmacSHA256"));
            return mac.doFinal(text.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
