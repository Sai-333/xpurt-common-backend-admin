package com.xpurt.common.infra.adapters.storage;

import java.io.InputStream;

public interface FileStorageService {
    String upload(String bucket, String key, InputStream inputStream, String contentType, long contentLength);
    InputStream download(String bucket, String key);
    void delete(String bucket, String key);
    String generatePresignedUrl(String bucket, String key, int expirationMinutes);
}

