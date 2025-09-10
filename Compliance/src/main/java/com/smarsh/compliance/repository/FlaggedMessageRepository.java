package com.smarsh.compliance.repository;

import com.smarsh.compliance.models.FlaggedMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// FlaggedMessageRepository.java
@Repository
public interface FlaggedMessageRepository extends JpaRepository<FlaggedMessage, Long> {
    // NEW: Add this method to find flagged messages by policy name
    List<FlaggedMessage> findByViolatedPolicyContaining(String policyName);

    // NEW: Additional helpful methods you might need
    List<FlaggedMessage> findByNetwork(String network);
    List<FlaggedMessage> findBySeverity(String severity);
    List<FlaggedMessage> findByNetworkAndSeverity(String network, String severity);
}
