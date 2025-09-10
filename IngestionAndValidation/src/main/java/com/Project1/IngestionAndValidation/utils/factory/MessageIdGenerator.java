package com.Project1.IngestionAndValidation.utils.factory;

import com.fasterxml.jackson.databind.JsonNode;

public interface MessageIdGenerator {
    String generate(JsonNode payload);
}