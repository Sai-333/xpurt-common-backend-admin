package com.xpurt.common.infra.adapters.storage;

import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;

@Slf4j
public class LocalFileStorageService implements FileStorageService {
    private final String basePath;
    private final String baseUrl;

    public LocalFileStorageService(String basePath, String baseUrl) {
        this.basePath = basePath;
        this.baseUrl = baseUrl;
    }

    private Path getStoragePath() {
        Path path = Paths.get(basePath);
        try {
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to create storage directory", e);
        }
        return path;
    }

    private Path getBucketPath(String bucket) {
        Path bucketPath = getStoragePath().resolve(bucket != null ? bucket : "default");
        try {
            if (!Files.exists(bucketPath)) {
                Files.createDirectories(bucketPath);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to create bucket directory", e);
        }
        return bucketPath;
    }

    @Override
    public String upload(String bucket, String key, InputStream inputStream, String contentType, long contentLength) {
        try {
            Path bucketPath = getBucketPath(bucket);
            Path filePath = bucketPath.resolve(key);
            
            // Create parent directories if they don't exist
            Files.createDirectories(filePath.getParent());
            
            // Write file
            try (OutputStream outputStream = Files.newOutputStream(filePath)) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
            }
            
            log.info("Uploaded file to local storage: {}/{}", bucket != null ? bucket : "default", key);
            return key;
        } catch (IOException e) {
            log.error("Failed to upload file to local storage", e);
            throw new RuntimeException("Failed to upload file", e);
        }
    }

    @Override
    public InputStream download(String bucket, String key) {
        try {
            Path bucketPath = getBucketPath(bucket);
            Path filePath = bucketPath.resolve(key);
            
            if (!Files.exists(filePath)) {
                throw new FileNotFoundException("File not found: " + key);
            }
            
            return Files.newInputStream(filePath);
        } catch (IOException e) {
            log.error("Failed to download file from local storage", e);
            throw new RuntimeException("Failed to download file", e);
        }
    }

    @Override
    public void delete(String bucket, String key) {
        try {
            Path bucketPath = getBucketPath(bucket);
            Path filePath = bucketPath.resolve(key);
            
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                log.info("Deleted file from local storage: {}/{}", bucket != null ? bucket : "default", key);
            } else {
                log.warn("File not found for deletion: {}/{}", bucket != null ? bucket : "default", key);
            }
        } catch (IOException e) {
            log.error("Failed to delete file from local storage", e);
            throw new RuntimeException("Failed to delete file", e);
        }
    }

    @Override
    public String generatePresignedUrl(String bucket, String key, int expirationMinutes) {
        // For local file storage, return a direct URL
        // In production, you might want to generate a temporary token-based URL
        String bucketPart = bucket != null ? bucket : "default";
        return String.format("%s/%s/%s?expires=%d", baseUrl, bucketPart, key, 
                Instant.now().plusSeconds(expirationMinutes * 60).getEpochSecond());
    }
}

