package com.Project1.IngestionAndValidation.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.Instant;

@Data
@Builder
public class MessageResponse {
    private String status;
    private String message;
    private String stableId;
    private String correlationId;
    private Instant timestamp;
    private ErrorDetail error;
}