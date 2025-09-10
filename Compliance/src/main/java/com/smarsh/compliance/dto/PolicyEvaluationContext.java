package com.smarsh.compliance.dto;

import com.smarsh.compliance.models.CompliancePolicy;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PolicyEvaluationContext {
    private String tenantId;
    private String network;
    private String messageId;
    private String messageBody;
    private String messageSubject;
    private CompliancePolicy policy;
}