package com.Project1.IngestionAndValidation.events;

import lombok.Builder;
import lombok.Data;
import java.time.Instant;

@Data
@Builder
public class AuditEvent {
    private String serviceName;
    private String action;
    private String status;
    private String details;
    private Instant timestamp;
}