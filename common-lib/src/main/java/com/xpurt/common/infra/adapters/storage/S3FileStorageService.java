package com.xpurt.common.infra.adapters.storage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;

public class S3FileStorageService implements FileStorageService {
    private static final Logger log = LoggerFactory.getLogger(S3FileStorageService.class);
    private final String defaultBucket;
    private final String accessKey;
    private final String secretKey;
    private final String region;
    private final String endpoint;

    public S3FileStorageService(String defaultBucket, String accessKey, String secretKey, String region, String endpoint) {
        this.defaultBucket = defaultBucket;
        this.accessKey = accessKey;
        this.secretKey = secretKey;
        this.region = region;
        this.endpoint = endpoint;
    }

    @Override
    public String upload(String bucket, String key, InputStream inputStream, String contentType, long contentLength) {
        // TODO: Implement AWS S3 upload when AWS SDK dependency is properly configured
        log.warn("S3FileStorageService not fully implemented. Use mock/local storage for development.");
        throw new UnsupportedOperationException("S3FileStorageService requires AWS SDK implementation. Use storage.type=file for local development.");
    }

    @Override
    public InputStream download(String bucket, String key) {
        log.warn("S3FileStorageService not fully implemented.");
        throw new UnsupportedOperationException("S3FileStorageService requires AWS SDK implementation.");
    }

    @Override
    public void delete(String bucket, String key) {
        log.warn("S3FileStorageService not fully implemented.");
        throw new UnsupportedOperationException("S3FileStorageService requires AWS SDK implementation.");
    }

    @Override
    public String generatePresignedUrl(String bucket, String key, int expirationMinutes) {
        log.warn("S3FileStorageService not fully implemented.");
        throw new UnsupportedOperationException("S3FileStorageService requires AWS SDK implementation.");
    }
}

