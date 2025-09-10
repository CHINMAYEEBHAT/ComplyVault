package com.project_1.normalizer.exception;

public class DuplicateMessageException extends NormalizerException {
    public DuplicateMessageException(String messageId) {
        super("DUPLICATE_MESSAGE", "Message already processed: " + messageId, messageId);
    }
}
