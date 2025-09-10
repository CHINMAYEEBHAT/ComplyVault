package com.smarsh.compliance.service;

import com.smarsh.compliance.models.CompliancePolicy;
import com.smarsh.compliance.models.FlaggedMessage;
import com.smarsh.compliance.repository.CompliancePolicyRepository;
import com.smarsh.compliance.repository.FlaggedMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class RegexPolicyEvaluator implements PolicyEvaluationStrategy {

    private final CompliancePolicyRepository policyRepository;
    private final FlaggedMessageRepository flaggedMessageRepository;
    private final AuditProducer auditProducer;

    @Override
    public List<FlaggedMessage> evaluate(String tenantId, String network, String messageId, String body, String subject) {
        List<CompliancePolicy> policies = policyRepository.findByTenantIdAndNetworkAndEnabledTrue(tenantId, network);
        List<FlaggedMessage> flagged = new ArrayList<>();

        for (CompliancePolicy policy : policies) {
            Pattern pattern = Pattern.compile(policy.getRegex(), Pattern.CASE_INSENSITIVE);

            if (body != null && pattern.matcher(body).find()) {
                flagged.add(storeViolation(tenantId, network, messageId, body, "body", policy));
            }
            if (subject != null && pattern.matcher(subject).find()) {
                flagged.add(storeViolation(tenantId, network, messageId, subject, "subject", policy));
            }
        }

        return flagged;
    }

    private FlaggedMessage storeViolation(String tenantId, String network, String messageId, String content, String fieldType, CompliancePolicy policy) {
        FlaggedMessage violation = FlaggedMessage.builder()
                .messageId(messageId)
                .network(network)
                .content(content)
                .violatedPolicy(policy.getName() + " (" + fieldType + ")")
                .severity(policy.getSeverity())
                .build();

        flaggedMessageRepository.save(violation);

        auditProducer.sendAudit(
                "ComplianceEngine",
                "PolicyViolation",
                "Flagged",
                String.format("Tenant %s | Message %s violated %s", tenantId, messageId, policy.getName())
        );

        return violation;
    }
}

