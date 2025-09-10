package com.Project1.IngestionAndValidation.Validation.strategy;

import com.fasterxml.jackson.databind.JsonNode;
import com.Project1.IngestionAndValidation.exceptions.ValidationException;

public interface ValidationStrategy {
    void validate(JsonNode payload) throws ValidationException;
    boolean supports(String network);
}