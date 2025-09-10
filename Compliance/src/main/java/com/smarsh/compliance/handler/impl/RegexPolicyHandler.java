package com.smarsh.compliance.handler.impl;

import com.smarsh.compliance.dto.PolicyEvaluationContext;
import com.smarsh.compliance.dto.PolicyEvaluationResult;
import com.smarsh.compliance.dto.PolicyViolation;
import com.smarsh.compliance.exception.PolicyEvaluationException;
import com.smarsh.compliance.handler.BasePolicyHandler;
import com.smarsh.compliance.service.AuditProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

@Component
@RequiredArgsConstructor
@Slf4j
public class RegexPolicyHandler extends BasePolicyHandler {

    private final AuditProducer auditProducer;

    @Override
    public String getHandlerType() {
        return "REGEX";
    }

    @Override
    public boolean canHandle(String policyType) {
        return "REGEX".equalsIgnoreCase(policyType);
    }

    @Override
    protected PolicyEvaluationResult doHandle(PolicyEvaluationContext context) throws PolicyEvaluationException {
        PolicyEvaluationResult result = PolicyEvaluationResult.createPassed();

        try {
            Pattern pattern = Pattern.compile(context.getPolicy().getRegex(), Pattern.CASE_INSENSITIVE);

            // Check body
            if (context.getMessageBody() != null && pattern.matcher(context.getMessageBody()).find()) {
                PolicyViolation violation = createViolation(context, "body", context.getMessageBody());
                result.addViolation(violation);
                auditViolation(context, "body");
            }

            // Check subject
            if (context.getMessageSubject() != null && pattern.matcher(context.getMessageSubject()).find()) {
                PolicyViolation violation = createViolation(context, "subject", context.getMessageSubject());
                result.addViolation(violation);
                auditViolation(context, "subject");
            }

        } catch (PatternSyntaxException e) {
            throw new PolicyEvaluationException("Invalid regex pattern in policy: " + context.getPolicy().getName(), e);
        }

        return result;
    }

    private PolicyViolation createViolation(PolicyEvaluationContext context, String fieldType, String content) {
        return PolicyViolation.builder()
                .messageId(context.getMessageId())
                .network(context.getNetwork())
                .content(content)
                .violatedPolicy(context.getPolicy().getName() + " (" + fieldType + ")")
                .severity(context.getPolicy().getSeverity())
                .policyId(context.getPolicy().getId())
                .fieldType(fieldType)
                .build();
    }

    private void auditViolation(PolicyEvaluationContext context, String fieldType) {
        auditProducer.sendAudit(
                "RegexPolicyHandler",
                "PolicyViolation",
                "Flagged",
                String.format("Message %s violated policy %s (field=%s)",
                        context.getMessageId(), context.getPolicy().getName(), fieldType)
        );
    }
}
