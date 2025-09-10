package com.Project1.IngestionAndValidation.Validation.strategy;

import com.fasterxml.jackson.databind.JsonNode;
import com.Project1.IngestionAndValidation.exceptions.ValidationException;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class SlackValidationStrategy implements ValidationStrategy {
    @Override
    public void validate(JsonNode payload) throws ValidationException {
        validateRequired(payload, "tenantId", "network", "user", "text", "timestamp", "team", "channel");
    }

    @Override
    public boolean supports(String network) {
        return "slack".equalsIgnoreCase(network);
    }

    private void validateRequired(JsonNode node, String... fields) {
        for (String field : fields) {
            if (!node.hasNonNull(field) || node.get(field).asText().trim().isEmpty()) {
                throw new ValidationException("Missing required field: " + field,
                        Map.of("field", field, "node", node.toString()));
            }
        }
    }
}