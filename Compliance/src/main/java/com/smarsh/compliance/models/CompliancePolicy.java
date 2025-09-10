package com.smarsh.compliance.models;

import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "compliance_policies")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CompliancePolicy {
    @Id
    private String id;
    private String tenantId;
    private String network;
    private String name;
    private String description;
    private String regex;
    private String severity;
    private boolean enabled;

    // New field for chain of responsibility
    @Builder.Default
    private String type = "REGEX"; // REGEX, EMAIL_DETECTION, PII_DETECTION, etc.

    @Builder.Default
    private int order = 0; // Execution order in chain
}
