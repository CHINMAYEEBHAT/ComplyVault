package com.project_1.normalizer.exception;

public class StorageException extends NormalizerException {
    public StorageException(String message, Throwable cause) {
        super("STORAGE_ERROR", message, cause);
    }
}
