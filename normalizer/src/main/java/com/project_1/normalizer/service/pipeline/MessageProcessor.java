package com.project_1.normalizer.service.pipeline;

import com.project_1.normalizer.model.CanonicalMessage;

public interface MessageProcessor {
    void process(MessageProcessingContext context);
    boolean canProcess(MessageProcessingContext context);
}