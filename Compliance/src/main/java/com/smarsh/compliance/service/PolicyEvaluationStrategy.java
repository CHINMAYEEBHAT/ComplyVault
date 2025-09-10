package com.smarsh.compliance.service;

import com.smarsh.compliance.models.FlaggedMessage;

import java.util.List;

public interface PolicyEvaluationStrategy {
    List<FlaggedMessage> evaluate(String tenantId, String network, String messageId, String body, String subject);
}

