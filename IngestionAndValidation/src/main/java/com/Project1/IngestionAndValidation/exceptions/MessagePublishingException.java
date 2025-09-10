package com.Project1.IngestionAndValidation.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class MessagePublishingException extends MessageProcessingException {
    public MessagePublishingException(String message, Object context, Throwable cause) {
        super(message, "PUBLISHING_ERROR", context, cause);
    }
}