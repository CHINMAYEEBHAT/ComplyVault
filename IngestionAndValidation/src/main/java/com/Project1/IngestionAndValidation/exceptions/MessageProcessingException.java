package com.Project1.IngestionAndValidation.exceptions;

public abstract class MessageProcessingException extends RuntimeException {
    private final String errorCode;
    private final Object context;

    protected MessageProcessingException(String message, String errorCode, Object context) {
        super(message);
        this.errorCode = errorCode;
        this.context = context;
    }

    protected MessageProcessingException(String message, String errorCode, Object context, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.context = context;
    }

    public String getErrorCode() { return errorCode; }
    public Object getContext() { return context; }
}