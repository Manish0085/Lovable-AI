package com.lovable.lovable_ai.config;

import io.minio.MinioClient;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for MinIO object storage.
 *
 * Binds MinIO connection properties from application configuration
 * and provides a reusable MinioClient bean.
 */
@Slf4j
@Data
@Configuration
@ConfigurationProperties(prefix = "minio")
public class StorageConfig {

    /**
     * MinIO server endpoint URL.
     */
    private String url;

    /**
     * MinIO access key used for authentication.
     */
    private String accessKey;

    /**
     * MinIO secret key used for authentication.
     */
    private String secretKey;

    /**
     * Creates and configures the MinIO client.
     *
     * @return configured MinioClient instance
     */
    @Bean(destroyMethod = "close")
    public MinioClient minioClient() {

        if (url == null || url.isBlank()
                || accessKey == null || accessKey.isBlank()
                || secretKey == null || secretKey.isBlank()) {
            throw new IllegalStateException(
                    "MinIO configuration is incomplete. Check minio.url, minio.access-key and minio.secret-key."
            );
        }

        log.info("Initializing MinIO storage client");

        return MinioClient.builder()
                .endpoint(url)
                .credentials(accessKey, secretKey)
                .build();
    }
}