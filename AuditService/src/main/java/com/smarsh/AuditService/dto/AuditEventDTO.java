package com.smarsh.AuditService.dto;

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
}

