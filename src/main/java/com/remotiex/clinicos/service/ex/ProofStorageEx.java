package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.service.ex.S3PresignerEx.Credentials;
import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Transfer screenshots in S3. They never pass through this server: the app uploads and opens them with links that
 * work for a few minutes, and the bucket itself is private.
 */
@Component
public class ProofStorageEx {

    private static final Duration LINK_LIFE = Duration.ofMinutes(5);
    private static final Duration RENEW_BEFORE = Duration.ofMinutes(10);
    /** Where ECS hands a container the credentials of its role. */
    private static final String ECS_HOST = "http://169.254.170.2";
    private static final String ECS_PATH = "AWS_CONTAINER_CREDENTIALS_RELATIVE_URI";

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private final ProofStoragePropertiesEx settings;
    private final RestClient http;
    private Credentials roleCredentials;
    private Instant roleCredentialsUntil = Instant.MIN;

    public ProofStorageEx(ProofStoragePropertiesEx settings) {
        this.settings = settings;
        SimpleClientHttpRequestFactory requests = new SimpleClientHttpRequestFactory();
        requests.setConnectTimeout(Duration.ofSeconds(3));
        requests.setReadTimeout(Duration.ofSeconds(10));
        this.http = RestClient.builder().requestFactory(requests).build();
    }

    public boolean enabled() {
        return !blank(settings.bucket());
    }

    /** The upload must send exactly this type and this many bytes. */
    public String uploadLink(String key, String contentType, long bytes) {
        return link("PUT", key, Map.of("content-type", contentType, "content-length", String.valueOf(bytes)));
    }

    public String viewLink(String key) {
        return link("GET", key, Map.of());
    }

    public boolean exists(String key) {
        return http
            .head()
            .uri(URI.create(link("HEAD", key, Map.of())))
            .exchange((request, response) -> {
                HttpStatusCode status = response.getStatusCode();
                // Without permission to list the bucket, S3 answers 403 for an object that isn't there.
                if (status.is2xxSuccessful() || status.value() == 404 || status.value() == 403) {
                    return status.is2xxSuccessful();
                }
                throw new IllegalStateException("The screenshot storage answered " + status);
            });
    }

    private String link(String method, String key, Map<String, String> headers) {
        String base = blank(settings.endpoint())
            ? "https://" + settings.bucket() + ".s3." + settings.region() + ".amazonaws.com/"
            : settings.endpoint() + "/" + settings.bucket() + "/";
        return S3PresignerEx.presign(credentials(), settings.region(), method, URI.create(base + key), headers, Instant.now(), LINK_LIFE);
    }

    private synchronized Credentials credentials() {
        if (!blank(settings.accessKeyId())) {
            return new Credentials(settings.accessKeyId(), settings.secretAccessKey(), null);
        }
        if (Instant.now().isAfter(roleCredentialsUntil)) {
            String path = System.getenv(ECS_PATH);
            if (blank(path)) {
                throw new IllegalStateException("payment-proofs.bucket is set, but there are no credentials for it");
            }
            JsonNode answer = JSON.readTree(
                http
                    .get()
                    .uri(URI.create(ECS_HOST + path))
                    .retrieve()
                    .body(String.class)
            );
            roleCredentials = new Credentials(
                answer.path("AccessKeyId").asString(),
                answer.path("SecretAccessKey").asString(),
                answer.path("Token").asString()
            );
            roleCredentialsUntil = Instant.parse(answer.path("Expiration").asString()).minus(RENEW_BEFORE);
        }
        return roleCredentials;
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
