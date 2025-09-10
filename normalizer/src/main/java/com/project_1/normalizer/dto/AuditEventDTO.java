
package com.project_1.normalizer.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AuditEventDTO {
    private String serviceName;
    private String action;
    private String status;
    private String details;
    private Instant timestamp;

    // Convenience constructor for messageId
    public AuditEventDTO(String serviceName, String action, String status, String details, Instant timestamp, String messageId) {
        this.serviceName = serviceName;
        this.action = action;
        this.status = status;
        this.details = details + " | messageId: " + messageId;
        this.timestamp = timestamp;
    }
}



