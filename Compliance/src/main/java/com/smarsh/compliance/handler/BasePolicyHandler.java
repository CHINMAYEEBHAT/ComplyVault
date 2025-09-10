package com.smarsh.compliance.handler;

import com.smarsh.compliance.dto.PolicyEvaluationContext;
import com.smarsh.compliance.dto.PolicyEvaluationResult;
import com.smarsh.compliance.exception.PolicyEvaluationException;
import com.smarsh.compliance.handler.impl.PolicyHandler;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public abstract class BasePolicyHandler implements PolicyHandler {
    private PolicyHandler nextHandler;

    @Override
    public PolicyHandler setNext(PolicyHandler nextHandler) {
        this.nextHandler = nextHandler;
        return nextHandler;
    }

    @Override
    public final PolicyEvaluationResult handle(PolicyEvaluationContext context) throws PolicyEvaluationException {
        try {
            if (canHandle(context.getPolicy().getType())) {
                log.debug("Handler {} processing policy {}", getHandlerType(), context.getPolicy().getName());
                PolicyEvaluationResult result = doHandle(context);

                // Continue chain if no violations found
                if (!result.hasViolations() && nextHandler != null) {
                    PolicyEvaluationResult nextResult = nextHandler.handle(context);
                    result.mergeResults(nextResult);
                }
                return result;
            } else if (nextHandler != null) {
                return nextHandler.handle(context);
            } else {
                log.warn("No handler found for policy type: {}", context.getPolicy().getType());
                return PolicyEvaluationResult.createPassed();
            }
        } catch (Exception e) {
            log.error("Error in policy handler {}: {}", getHandlerType(), e.getMessage(), e);
            throw new PolicyEvaluationException("Failed to evaluate policy: " + context.getPolicy().getName(), e);
        }
    }

    protected abstract PolicyEvaluationResult doHandle(PolicyEvaluationContext context) throws PolicyEvaluationException;
}
