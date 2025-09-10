package com.Project1.IngestionAndValidation.context;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;
import java.time.Instant;

@Data
public class ProcessingContext {
    private final String rawPayload;
    private JsonNode payload;
    private String stableId;
    private final Instant startTime = Instant.now();

    public ProcessingContext(String rawPayload) {
        this.rawPayload = rawPayload;
    }
}