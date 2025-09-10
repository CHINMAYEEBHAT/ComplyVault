package com.Project1.IngestionAndValidation.storage;

public interface StorageService {
    String store(String key, String content);
    String retrieve(String key);
    void delete(String key);
}