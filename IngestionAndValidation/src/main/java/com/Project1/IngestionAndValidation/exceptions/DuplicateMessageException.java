package com.Project1.IngestionAndValidation.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class DuplicateMessageException extends MessageProcessingException {
    public DuplicateMessageException(String stableId, Object context) {
        super("Duplicate message detected with stableId: " + stableId, "DUPLICATE_MESSAGE", context);
    }
}