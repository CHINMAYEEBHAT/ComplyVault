package com.smarsh.compliance.repository;

import com.smarsh.compliance.models.CompliancePolicy;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// CompliancePolicyRepository.java
@Repository
public interface CompliancePolicyRepository extends MongoRepository<CompliancePolicy, String> {
    List<CompliancePolicy> findByTenantIdAndNetworkAndEnabledTrue(String tenantId, String network);

    Optional<Object> findByTenantIdAndName(String tenantId, String name);
    List<CompliancePolicy> findByNetworkAndEnabledTrue(String network);
}

