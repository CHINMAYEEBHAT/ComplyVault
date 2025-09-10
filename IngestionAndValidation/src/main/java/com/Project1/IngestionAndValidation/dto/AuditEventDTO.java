package com.Project1.IngestionAndValidation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuditEventDTO {
    private String serviceName;
    private String action;
    private String status;
    private String details;
    private Instant timestamp;

    public AuditEventDTO(String ingestionAndValidation, String action, String status, String details, Instant now, String stableId, String tenantId, String network, String messageId) {
        this.serviceName = ingestionAndValidation;
        this.action = action;
        this.status = status;
        this.details = details + ", stableId: " + stableId + ", tenantId: " + tenantId + ", network: " + network + ", messageId: " + messageId;
        this.timestamp = now;
    }

}
