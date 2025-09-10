package com.Project1.Search.exception;

public class SearchOperationException extends RuntimeException {
    public SearchOperationException(String message) {
        super(message);
    }

    public SearchOperationException(String message, Throwable cause) {
        super(message, cause);
    }
}

