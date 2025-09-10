package com.Project1.IngestionAndValidation.Validation.strategy;

import com.fasterxml.jackson.databind.JsonNode;
import com.Project1.IngestionAndValidation.exceptions.ValidationException;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Service
public class ValidationContext {
    private final List<ValidationStrategy> strategies;

    public ValidationContext(List<ValidationStrategy> strategies) {
        this.strategies = strategies;
    }

    public void validate(JsonNode payload) throws ValidationException {
        String network = payload.path("network").asText();

        ValidationStrategy strategy = strategies.stream()
                .filter(s -> s.supports(network))
                .findFirst()
                .orElseThrow(() -> new ValidationException(
                        "No validation strategy found for network: " + network,
                        Map.of("network", network)));

        strategy.validate(payload);
    }
}