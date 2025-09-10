package com.project_1.normalizer.exception;

public class NormalizerException extends RuntimeException {
    private final String errorCode;
    private final Object[] args;

    public NormalizerException(String errorCode, String message, Object... args) {
        super(message);
        this.errorCode = errorCode;
        this.args = args;
    }

    public NormalizerException(String errorCode, String message, Throwable cause, Object... args) {
        super(message, cause);
        this.errorCode = errorCode;
        this.args = args;
    }

    public String getErrorCode() { return errorCode; }
    public Object[] getArgs() { return args; }
}
