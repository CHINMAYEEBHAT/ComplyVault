package com.Project1.IngestionAndValidation.Validation.strategy;

import com.fasterxml.jackson.databind.JsonNode;
import com.Project1.IngestionAndValidation.exceptions.ValidationException;
import org.springframework.stereotype.Component;
import java.util.Map;

//@Component
//public class EmailValidationStrategy implements ValidationStrategy {
//    @Override
//    public void validate(JsonNode payload) throws ValidationException {
//        validateRequired(payload, "tenantId", "network", "payload");
//
//        JsonNode emailPayload = payload.get("payload");
//        if (emailPayload != null) {
//            validateRequired(emailPayload, "from", "to", "subject", "body", "sentAt");
//            validateEmailFormat(emailPayload.get("from").asText());
//        }
//    }

@Component
public class EmailValidationStrategy implements ValidationStrategy {
    @Override
    public void validate(JsonNode payload) throws ValidationException {
        validateRequired(payload, "tenantId", "network");  // remove "payload"

        JsonNode emailPayload = payload.get("payload");
        if (emailPayload == null || emailPayload.isNull()) {
            throw new ValidationException("Missing required field: payload",
                    Map.of("field", "payload", "node", payload.toString()));
        }

        validateRequired(emailPayload, "from", "to", "subject", "body", "sentAt");
        validateEmailFormat(emailPayload.get("from").asText());
    }


    @Override
    public boolean supports(String network) {
        return "email".equalsIgnoreCase(network);
    }

    private void validateRequired(JsonNode node, String... fields) {
        for (String field : fields) {
            JsonNode value = node.get(field);
            if (value == null || value.isNull()) {
                throw new ValidationException("Missing required field: " + field,
                        Map.of("field", field, "node", node.toString()));
            }

            // If it's an array, check it has at least one element
            if (value.isArray() && value.size() == 0) {
                throw new ValidationException("Empty array for field: " + field,
                        Map.of("field", field, "node", node.toString()));
            }

            // If it's a text node, ensure it's not empty
            if (value.isTextual() && value.asText().trim().isEmpty()) {
                throw new ValidationException("Empty value for field: " + field,
                        Map.of("field", field, "node", node.toString()));
            }
        }
    }


    private void validateEmailFormat(String email) {
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new ValidationException("Invalid email format: " + email,
                    Map.of("email", email));
        }
    }
}