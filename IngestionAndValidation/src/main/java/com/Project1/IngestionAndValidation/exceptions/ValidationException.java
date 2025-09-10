package com.Project1.IngestionAndValidation.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class ValidationException extends MessageProcessingException {
    public ValidationException(String message, Object context) {
        super(message, "VALIDATION_FAILED", context);
    }

    public ValidationException(String message, Object context, Throwable cause) {
        super(message, "VALIDATION_FAILED", context, cause);
    }
}