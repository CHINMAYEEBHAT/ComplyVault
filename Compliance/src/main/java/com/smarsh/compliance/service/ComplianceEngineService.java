package com.smarsh.compliance.service;

import com.smarsh.compliance.dto.PolicyEvaluationContext;
import com.smarsh.compliance.dto.PolicyEvaluationResult;
import com.smarsh.compliance.dto.PolicyViolation;
import com.smarsh.compliance.exception.PolicyChainException;
import com.smarsh.compliance.exception.PolicyEvaluationException;
import com.smarsh.compliance.factory.PolicyChainFactory;
import com.smarsh.compliance.handler.impl.PolicyHandler;
import com.smarsh.compliance.models.CompliancePolicy;
import com.smarsh.compliance.models.FlaggedMessage;
import com.smarsh.compliance.models.MessageDocument;
import com.smarsh.compliance.repository.CompliancePolicyRepository;
import com.smarsh.compliance.repository.FlaggedMessageRepository;
import com.smarsh.compliance.repository.MessageSearchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.MDC;

@Slf4j
@Service
@RequiredArgsConstructor
public class ComplianceEngineService {

    private final CompliancePolicyRepository policyRepository;
    private final FlaggedMessageRepository flaggedMessageRepository;
    private final MessageSearchRepository messageSearchRepository;
    private final AuditProducer auditProducer;
    private final PolicyChainFactory policyChainFactory;

    public List<FlaggedMessage> evaluateAndStore(
            String tenantId,
            String network,
            String messageId,
            String contentBody,
            String contentSubject

    ) throws PolicyEvaluationException, PolicyChainException {

        // Fetch enabled policies ordered by execution order
        List<CompliancePolicy> policies = policyRepository
                .findByTenantIdAndNetworkAndEnabledTrue(tenantId, network)
                .stream()
                .sorted(Comparator.comparingInt(CompliancePolicy::getOrder))
                .collect(Collectors.toList());

        if (policies.isEmpty()) {
            log.info("No policies found for tenant={} network={}", tenantId, network);
            return new ArrayList<>();
        }

        log.info("Evaluating messageId={} for tenant={} network={} with {} policies",
                messageId, tenantId, network, policies.size());

        // Create evaluation context
        PolicyEvaluationContext context = PolicyEvaluationContext.builder()
                .tenantId(tenantId)
                .network(network)
                .messageId(messageId)
                .messageBody(contentBody)
                .messageSubject(contentSubject)
                .build();

        List<FlaggedMessage> flaggedMessages = new ArrayList<>();

        // Process each policy through the chain
        for (CompliancePolicy policy : policies) {
            context.setPolicy(policy);

            // Create chain for this policy type
            PolicyHandler chain = policyChainFactory.createChain(List.of(policy));

            try {
                PolicyEvaluationResult result = chain.handle(context);

                if (result.hasViolations()) {
                    // Convert violations to flagged messages
                    List<FlaggedMessage> violations = result.getViolations()
                            .stream()
                            .map(this::convertToFlaggedMessage)
                            .collect(Collectors.toList());

                    flaggedMessages.addAll(violations);
                    flaggedMessageRepository.saveAll(violations);
                }
            } catch (PolicyEvaluationException e) {
                log.error("Failed to evaluate policy {} for message {}: {}",
                        policy.getName(), messageId, e.getMessage());
                auditProducer.sendAudit(
                        "ComplianceEngine",
                        "PolicyEvaluationError",
                        "Error",
                        String.format("Failed to evaluate policy %s: %s", policy.getName(), e.getMessage())
                );
                // Continue with other policies instead of failing completely
            }
        }

        // Audit final result
        if (flaggedMessages.isEmpty()) {
            auditProducer.sendAudit(
                    "ComplianceEngine",
                    "PolicyEvaluation",
                    "Passed",
                    String.format("Message %s passed all policies (tenant=%s, network=%s)",
                            messageId, tenantId, network)
            );
        }

        return flaggedMessages;
    }

    public List<FlaggedMessage> evaluateNetworkMessages(String tenantId, String network)
            throws PolicyEvaluationException, PolicyChainException {

        List<CompliancePolicy> policies = policyRepository
                .findByTenantIdAndNetworkAndEnabledTrue(tenantId, network)
                .stream()
                .sorted(Comparator.comparingInt(CompliancePolicy::getOrder))
                .collect(Collectors.toList());

        log.info("Loaded {} policies for tenant={} network={}", policies.size(), tenantId, network);

        List<MessageDocument> messages = messageSearchRepository.findByNetwork(network);
        log.info("Found {} messages in Elasticsearch for network={}", messages.size(), network);

        List<FlaggedMessage> allFlagged = new ArrayList<>();

        for (MessageDocument msg : messages) {
            try {
                List<FlaggedMessage> flagged = evaluateAndStore(
                        tenantId,
                        msg.getNetwork(),
                        msg.getId(),
                        msg.getContent() != null ? msg.getContent().getBody() : null,
                        msg.getContent() != null ? msg.getContent().getSubject() : null
                );
                allFlagged.addAll(flagged);
            } catch (Exception e) {
                log.error("Failed to evaluate message {}: {}", msg.getId(), e.getMessage());
                // Continue processing other messages
            }
        }

        log.info("Network scan completed. Total violations found: {}", allFlagged.size());

        auditProducer.sendAudit(
                "ComplianceEngine",
                "NetworkScan",
                allFlagged.isEmpty() ? "Passed" : "Violated",
                String.format("Network=%s scan completed. %d violations found", network, allFlagged.size())
        );

        return allFlagged;
    }

    public List<FlaggedMessage> getAllFlagged() {
        List<FlaggedMessage> flagged = flaggedMessageRepository.findAll();

        auditProducer.sendAudit(
                "ComplianceEngine",
                "FetchFlagged",
                flagged.isEmpty() ? "NoneFound" : "Found",
                String.format("Retrieved %d flagged messages", flagged.size())
        );

        return flagged;
    }

    private FlaggedMessage convertToFlaggedMessage(PolicyViolation violation) {
        return FlaggedMessage.builder()
                .messageId(violation.getMessageId())
                .network(violation.getNetwork())
                .content(violation.getContent())
                .violatedPolicy(violation.getViolatedPolicy())
                .severity(violation.getSeverity())
                .policyId(violation.getPolicyId())
                .timestamp(violation.getTimestamp())
                .build();
    }
}