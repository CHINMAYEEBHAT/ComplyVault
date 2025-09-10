package com.Project1.IngestionAndValidation.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class StorageException extends MessageProcessingException {
    public StorageException(String message, Object context, Throwable cause) {
        super(message, "STORAGE_ERROR", context, cause);
    }

    public Object getStableId() {
        return getContext();
    }
}