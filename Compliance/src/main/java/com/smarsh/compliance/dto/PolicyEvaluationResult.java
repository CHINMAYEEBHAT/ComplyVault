package com.smarsh.compliance.dto;

import lombok.Data;
import lombok.Builder;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
public class PolicyEvaluationResult {
    @Builder.Default
    private List<PolicyViolation> violations = new ArrayList<>();
    @Builder.Default
    private boolean passed = true;
    private String message;

    public static PolicyEvaluationResult createPassed() {
        return PolicyEvaluationResult.builder()
                .passed(true)
                .message("All policies passed")
                .build();
    }

    public static PolicyEvaluationResult createFailed(String message) {
        return PolicyEvaluationResult.builder()
                .passed(false)
                .message(message)
                .build();
    }

    public void addViolation(PolicyViolation violation) {
        this.violations.add(violation);
        this.passed = false;
    }

    public boolean hasViolations() {
        return !violations.isEmpty();
    }

    public void mergeResults(PolicyEvaluationResult other) {
        if (other != null) {
            this.violations.addAll(other.getViolations());
            if (other.hasViolations()) {
                this.passed = false;
            }
        }
    }
}