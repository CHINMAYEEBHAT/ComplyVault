package com.project_1.normalizer.exception;

public class MessageProcessingException extends NormalizerException {
    public MessageProcessingException(String message, Throwable cause) {
        super("MSG_PROCESSING_ERROR", message, cause);
    }
}

