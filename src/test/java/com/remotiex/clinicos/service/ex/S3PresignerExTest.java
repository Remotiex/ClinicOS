package com.remotiex.clinicos.service.ex;

import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.service.ex.S3PresignerEx.Credentials;
import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;

class S3PresignerExTest {

    private static final Instant NOW = Instant.parse("2013-05-24T00:00:00Z");
    private static final URI OBJECT = URI.create("https://examplebucket.s3.amazonaws.com/test.txt");
    /** The published example keys from the AWS documentation. They open nothing. */
    private static final String ID = "AKIAIOSFODNN7EXAMPLE";
    private static final String SECRET = "wJalrXUtnFEMI/K7MDENG/bPxRfiCYEXAMPLEKEY";

    /** "Authenticating Requests: Using Query Parameters (AWS Signature Version 4)" in the S3 API reference. */
    @Test
    void matchesTheExampleInTheAwsDocumentation() {
        String link = S3PresignerEx.presign(
            new Credentials(ID, SECRET, null),
            "us-east-1",
            "GET",
            OBJECT,
            Map.of(),
            NOW,
            Duration.ofDays(1)
        );
        assertThat(link).endsWith("&X-Amz-Signature=aeeed9bbccd4d02ee5c0109b86d86835f995330da4c265957d157751f604d404");
    }

    @Test
    void theTypeTheSizeAndTheSessionAreSigned() {
        String link = S3PresignerEx.presign(
            new Credentials(ID, SECRET, "a+b/c="),
            "eu-west-1",
            "PUT",
            OBJECT,
            Map.of("Content-Type", "image/png", "Content-Length", "10"),
            NOW,
            Duration.ofMinutes(5)
        );
        assertThat(link).contains(
            "X-Amz-SignedHeaders=content-length%3Bcontent-type%3Bhost",
            "X-Amz-Security-Token=a%2Bb%2Fc%3D",
            "X-Amz-Expires=300"
        );
    }
}
