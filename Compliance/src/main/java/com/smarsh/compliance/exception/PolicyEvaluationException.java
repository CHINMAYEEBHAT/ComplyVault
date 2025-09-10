package com.smarsh.compliance.exception;

public class PolicyEvaluationException extends Exception {
    public PolicyEvaluationException(String message) {
        super(message);
    }

    public PolicyEvaluationException(String message, Throwable cause) {
        super(message, cause);
    }
}


