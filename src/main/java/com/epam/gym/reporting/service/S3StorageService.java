package com.epam.gym.reporting.service;

public interface S3StorageService {
    String uploadFile(String key, byte[] data, String contentType);
    byte[] downloadFile(String key);
    boolean fileExists(String key);
}
