package com.smarsh.compliance.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PolicyEngineFactory {

    private final RegexPolicyEvaluator regexPolicyEvaluator;

    public PolicyEvaluationStrategy getStrategy(String tenantId) {
        // ✅ For now, all tenants use regex
        // Later you can add AI-based policies, keyword-based policies, etc.
        return regexPolicyEvaluator;
    }
}

