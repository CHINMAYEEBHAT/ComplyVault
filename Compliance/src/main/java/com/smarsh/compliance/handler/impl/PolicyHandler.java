package com.smarsh.compliance.handler.impl;

import com.smarsh.compliance.dto.PolicyEvaluationContext;
import com.smarsh.compliance.dto.PolicyEvaluationResult;
import com.smarsh.compliance.exception.PolicyEvaluationException;

public interface PolicyHandler {
    PolicyHandler setNext(PolicyHandler nextHandler);
    PolicyEvaluationResult handle(PolicyEvaluationContext context) throws PolicyEvaluationException;
    String getHandlerType();
    boolean canHandle(String policyType);
}