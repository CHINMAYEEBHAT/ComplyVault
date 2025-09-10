package com.Project1.IngestionAndValidation.utils;

import com.Project1.IngestionAndValidation.utils.factory.MessageIdGenerator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.TreeMap;
import java.util.Iterator;
import java.util.Map;

@Component
public class Sha256MessageIdGenerator implements MessageIdGenerator {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String generate(JsonNode payload) {
        try {
            String normalized = normalizeJson(payload);
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(normalized.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Error generating stableMessageId", e);
        }
    }

    private String normalizeJson(JsonNode node) {
        if (node.isObject()) {
            Map<String, String> sorted = new TreeMap<>();
            Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> entry = fields.next();
                sorted.put(entry.getKey(), normalizeJson(entry.getValue()));
            }
            return sorted.toString();
        } else if (node.isArray()) {
            StringBuilder sb = new StringBuilder("[");
            for (JsonNode child : node) {
                sb.append(normalizeJson(child)).append(",");
            }
            sb.append("]");
            return sb.toString();
        } else {
            return node.asText();
        }
    }
}