package com.smarsh.compliance.factory;

import com.smarsh.compliance.handler.impl.PolicyHandler;
import com.smarsh.compliance.models.CompliancePolicy;
import com.smarsh.compliance.exception.PolicyChainException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class PolicyChainFactory {

    private final List<PolicyHandler> availableHandlers;

    public PolicyHandler createChain(List<CompliancePolicy> policies) throws PolicyChainException {
        if (policies == null || policies.isEmpty()) {
            throw new PolicyChainException("Cannot create chain with empty policies");
        }

        // Group handlers by type for quick lookup
        Map<String, PolicyHandler> handlerMap = availableHandlers.stream()
                .collect(Collectors.toMap(
                        PolicyHandler::getHandlerType,
                        Function.identity(),
                        (existing, replacement) -> existing
                ));

        PolicyHandler head = null;
        PolicyHandler current = null;

        for (CompliancePolicy policy : policies) {
            PolicyHandler handler = handlerMap.get(policy.getType());
            if (handler == null) {
                log.warn("No handler found for policy type: {}", policy.getType());
                continue;
            }

            if (head == null) {
                head = handler;
                current = handler;
            } else {
                current.setNext(handler);
                current = handler;
            }
        }

        if (head == null) {
            throw new PolicyChainException("No valid handlers found for the given policies");
        }

        log.info("Created policy chain with {} handlers", policies.size());
        return head;
    }
}
