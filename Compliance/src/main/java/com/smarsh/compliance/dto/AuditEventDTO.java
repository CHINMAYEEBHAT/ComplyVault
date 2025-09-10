package com.smarsh.compliance.dto;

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

    // Convenience constructor: auto-set timestamp
    public AuditEventDTO(String serviceName, String action, String status, String details) {
        this.serviceName = serviceName;
        this.action = action;
        this.status = status;
        this.details = details;
        this.timestamp = Instant.now();
    }
}
