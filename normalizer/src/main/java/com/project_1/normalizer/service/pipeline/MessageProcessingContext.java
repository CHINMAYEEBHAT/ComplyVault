package com.project_1.normalizer.service.pipeline;

import com.project_1.normalizer.model.CanonicalMessage;
import lombok.Data;

@Data
public class MessageProcessingContext {
    private String rawMessage;
    private CanonicalMessage canonicalMessage;
    private String network;
    private String messageId;
    private boolean processed = false;
    private Exception lastError;
}