package com.xpurt.common.infra.adapters.storage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Slf4j
@Configuration
public class FileStorageConfig {

    @Bean
    @Primary
    @ConditionalOnProperty(name = "storage.type", havingValue = "file", matchIfMissing = true)
    public FileStorageService localFileStorageService(
            @Value("${storage.file.base-path:./storage}") String basePath,
            @Value("${storage.file.base-url:http://localhost:8080/files}") String baseUrl) {
        log.info("Configuring LocalFileStorageService as the storage implementation");
        return new LocalFileStorageService(basePath, baseUrl);
    }

    @Bean
    @Primary
    @ConditionalOnProperty(name = "storage.type", havingValue = "s3")
    public FileStorageService s3FileStorageService(
            @Value("${storage.s3.bucket:xpurt-resumes}") String defaultBucket,
            @Value("${storage.s3.access-key:}") String accessKey,
            @Value("${storage.s3.secret-key:}") String secretKey,
            @Value("${storage.s3.region:us-east-1}") String region,
            @Value("${storage.s3.endpoint:}") String endpoint) {
        log.info("Configuring S3FileStorageService as the storage implementation");
        return new S3FileStorageService(defaultBucket, accessKey, secretKey, region, endpoint);
    }
}

