package com.smarsh.compliance.dto;

import lombok.Builder;
import lombok.Data;
import java.time.Instant;

@Data
@Builder
public class PolicyViolation {
    private String messageId;
    private String network;
    private String content;
    private String violatedPolicy;
    private String severity;
    private String policyId;
    private String fieldType;
    @Builder.Default
    private Instant timestamp = Instant.now();
}