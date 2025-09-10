package com.smarsh.compliance.service;

import com.smarsh.compliance.models.CompliancePolicy;
import com.smarsh.compliance.repository.CompliancePolicyRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TenantSetUpService {

    private final CompliancePolicyRepository policyRepository;

    public TenantSetUpService(CompliancePolicyRepository policyRepository) {
        this.policyRepository = policyRepository;
    }

    public CompliancePolicy addTenantPolicy(String tenantId,
                                            List<String> network,
                                            String name,
                                            String description,
                                            String regex,
                                            String severity) {
        // Check if policy with same name exists for this tenant (any network)
        policyRepository.findByTenantIdAndName(tenantId, name)
                .ifPresent(p -> {
                    throw new RuntimeException("Policy with the same name already exists for this tenant.");
                });

        CompliancePolicy policy = CompliancePolicy.builder()
                .tenantId(tenantId)
                .network(String.valueOf(network))
                .name(name)
                .description(description)
                .regex(regex)
                .severity(severity)
                .enabled(true)
                .build();

        return policyRepository.save(policy);
    }
}
