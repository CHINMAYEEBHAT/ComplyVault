package com.smarsh.compliance.exception;

public class PolicyChainException extends Exception {
    public PolicyChainException(String message) {
        super(message);
    }

    public PolicyChainException(String message, Throwable cause) {
        super(message, cause);
    }
}
