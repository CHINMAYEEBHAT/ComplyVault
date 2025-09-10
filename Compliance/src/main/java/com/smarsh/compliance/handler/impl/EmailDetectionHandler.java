package com.smarsh.compliance.handler.impl;

import com.smarsh.compliance.dto.PolicyEvaluationContext;
import com.smarsh.compliance.dto.PolicyEvaluationResult;
import com.smarsh.compliance.dto.PolicyViolation;
import com.smarsh.compliance.handler.BasePolicyHandler;
import com.smarsh.compliance.service.AuditProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class EmailDetectionHandler extends BasePolicyHandler {

    private final AuditProducer auditProducer;
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Z|a-z]{2,}\\b"
    );

    @Override
    public String getHandlerType() {
        return "EMAIL_DETECTION";
    }

    @Override
    public boolean canHandle(String policyType) {
        return "EMAIL_DETECTION".equalsIgnoreCase(policyType);
    }

    @Override
    protected PolicyEvaluationResult doHandle(PolicyEvaluationContext context) {
        PolicyEvaluationResult result = PolicyEvaluationResult.createPassed();

        String combinedContent = (context.getMessageBody() + " " +
                context.getMessageSubject()).toLowerCase();

        if (EMAIL_PATTERN.matcher(combinedContent).find()) {
            PolicyViolation violation = PolicyViolation.builder()
                    .messageId(context.getMessageId())
                    .network(context.getNetwork())
                    .content("Email address detected")
                    .violatedPolicy(context.getPolicy().getName() + " (email_detection)")
                    .severity(context.getPolicy().getSeverity())
                    .policyId(context.getPolicy().getId())
                    .fieldType("content")
                    .build();

            result.addViolation(violation);

            auditProducer.sendAudit(
                    "EmailDetectionHandler",
                    "PolicyViolation",
                    "Flagged",
                    String.format("Email detected in message %s", context.getMessageId())
            );
        }

        return result;
    }
}