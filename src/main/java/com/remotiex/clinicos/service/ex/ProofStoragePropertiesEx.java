package com.remotiex.clinicos.service.ex;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * The private S3 bucket that holds transfer screenshots. Without a bucket, uploads are off.
 *
 * @param endpoint another S3-compatible server, for trying this out without AWS. Empty: AWS itself.
 * @param accessKeyId for a server outside ECS. On ECS the container's own role is used and this stays empty.
 */
@ConfigurationProperties("payment-proofs")
public record ProofStoragePropertiesEx(
    String bucket,
    @DefaultValue("eu-west-1") String region,
    String endpoint,
    String accessKeyId,
    String secretAccessKey
) {}
