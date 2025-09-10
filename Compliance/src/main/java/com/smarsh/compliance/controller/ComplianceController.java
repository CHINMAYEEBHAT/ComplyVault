package com.smarsh.compliance.controller;

import com.smarsh.compliance.models.FlaggedMessage;
import com.smarsh.compliance.models.MessageRequest;
import com.smarsh.compliance.models.CompliancePolicy;
import com.smarsh.compliance.service.AuditProducer;
import com.smarsh.compliance.service.ComplianceEngineService;
import com.smarsh.compliance.repository.CompliancePolicyRepository;
import com.smarsh.compliance.repository.FlaggedMessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/compliance")
@RequiredArgsConstructor
@Slf4j
public class ComplianceController {

    private final ComplianceEngineService complianceEngineService;
    private final AuditProducer auditProducer;
    private final CompliancePolicyRepository policyRepository;
    private final FlaggedMessageRepository flaggedMessageRepository;

    // ---------------- Health Check ----------------
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", Instant.now());

        try {
            long policyCount = policyRepository.count();
            health.put("mongodb", Map.of("status", "UP", "policyCount", policyCount));
        } catch (Exception e) {
            health.put("mongodb", Map.of("status", "DOWN", "error", e.getMessage()));
        }

        try {
            long flaggedCount = flaggedMessageRepository.count();
            health.put("postgresql", Map.of("status", "UP", "flaggedCount", flaggedCount));
        } catch (Exception e) {
            health.put("postgresql", Map.of("status", "DOWN", "error", e.getMessage()));
        }

        return ResponseEntity.ok(health);
    }

    // ---------------- Policies ----------------
    @GetMapping("/policies")
    public ResponseEntity<List<CompliancePolicy>> getPolicies(
            @RequestParam(required = false) String network
    ) {
        try {
            if (network != null && !network.trim().isEmpty()) {
                return ResponseEntity.ok(policyRepository.findByNetworkAndEnabledTrue(network));
            }
            return ResponseEntity.ok(policyRepository.findAll());
        } catch (Exception e) {
            log.error("Error fetching policies", e);
            return ResponseEntity.status(500).body(Collections.emptyList());
        }
    }

    @GetMapping("/policies/network")
    public ResponseEntity<List<CompliancePolicy>> getPoliciesByNetwork(
            @RequestParam String network
    ) {
        if (network == null || network.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Collections.emptyList());
        }
        try {
            List<CompliancePolicy> policies = policyRepository.findByNetworkAndEnabledTrue(network);
            return ResponseEntity.ok(policies);
        } catch (Exception e) {
            log.error("Error fetching policies for network: " + network, e);
            return ResponseEntity.status(500).body(Collections.emptyList());
        }
    }

    // ---------------- Flagged Messages ----------------
    @GetMapping("/flagged")
    public ResponseEntity<List<FlaggedMessage>> getFlagged(
            @RequestParam(required = false) String policy
    ) {
        try {
            if (policy != null && !policy.trim().isEmpty()) {
                return ResponseEntity.ok(flaggedMessageRepository.findByViolatedPolicyContaining(policy));
            }
            return ResponseEntity.ok(complianceEngineService.getAllFlagged());
        } catch (Exception e) {
            log.error("Error fetching flagged messages", e);
            return ResponseEntity.status(500).body(Collections.emptyList());
        }
    }

    @GetMapping("/flagged/policy")
    public ResponseEntity<List<FlaggedMessage>> getFlaggedByPolicy(@RequestParam String policy) {
        if (policy == null || policy.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Collections.emptyList());
        }
        try {
            List<FlaggedMessage> flaggedMessages = flaggedMessageRepository.findByViolatedPolicyContaining(policy);
            return ResponseEntity.ok(flaggedMessages);
        } catch (Exception e) {
            log.error("Error fetching flagged messages for policy: " + policy, e);
            return ResponseEntity.status(500).body(Collections.emptyList());
        }
    }

    // ---------------- Evaluate & Scan ----------------
    @PostMapping("/evaluate")
    public ResponseEntity<List<FlaggedMessage>> evaluate(@RequestBody MessageRequest request) {
        try {
            if (request.getPayload() == null) {
                return ResponseEntity.badRequest().body(Collections.emptyList());
            }

            String tenantId = request.getTenantId();
            String contentBody = request.getPayload().getBody();
            String contentSubject = request.getPayload().getSubject();
            String network = request.getNetwork();
            String messageId = request.getMessageId();

            List<FlaggedMessage> violations = complianceEngineService.evaluateAndStore(
                    tenantId, network, messageId, contentBody, contentSubject
            );

            sendAudit("EvaluateMessage", messageId, violations);

            return ResponseEntity.ok(violations);
        } catch (Exception e) {
            log.error("Error evaluating message", e);
            return ResponseEntity.status(500).body(Collections.emptyList());
        }
    }

    @PostMapping("/scans")
    public ResponseEntity<List<FlaggedMessage>> scanNetwork(
            @RequestParam String tenantId,
            @RequestParam String network
    ) {
        if (network == null || network.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Collections.emptyList());
        }
        try {
            List<FlaggedMessage> violations = complianceEngineService.evaluateNetworkMessages(tenantId, network);
            sendAudit("ScanNetwork", "NETWORK_SCAN", violations);
            return ResponseEntity.ok(violations);
        } catch (Exception e) {
            log.error("Error scanning network: " + network, e);
            return ResponseEntity.status(500).body(Collections.emptyList());
        }
    }

    // ---------------- Helper Methods ----------------
    private void sendAudit(String action, String messageId, List<FlaggedMessage> violations) {
        auditProducer.sendAudit(
                "ComplianceController",
                action,
                violations.isEmpty() ? "Passed" : "Violated",
                String.format("Message %s processed with %d violations", messageId, violations.size())
        );
    }
}
