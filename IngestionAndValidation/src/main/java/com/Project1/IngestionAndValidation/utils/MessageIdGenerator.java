//// utils/MessageIdGenerator.java
//package com.Project1.IngestionAndValidation.utils;
//
//import com.Project1.IngestionAndValidation.Models.BaseMessageDTO;
//import com.Project1.IngestionAndValidation.services.AuditService;
//import com.fasterxml.jackson.databind.JsonNode;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.springframework.stereotype.Service;
//
//import java.nio.charset.StandardCharsets;
//import java.security.MessageDigest;
//import java.util.Base64;
//import java.util.Map;
//
//@Service
//public class MessageIdGenerator {
//    private static final ObjectMapper objectMapper = new ObjectMapper();
//    private AuditService auditService;
//
//    public MessageIdGenerator(AuditService auditService)
//    {
//        this.auditService=auditService;
//    }
//
//    public  String generate(JsonNode payload) {
//        try {
//            String json = objectMapper.writeValueAsString(payload); // stable JSON
//            MessageDigest digest = MessageDigest.getInstance("SHA-256");
//            System.out.println(json);
//            byte[] hash = digest.digest(json.getBytes(StandardCharsets.UTF_8));
//            String messageId=Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
//            auditService.logEvent(
//                        payload.get("tenantId").asText(),
//                    messageId,
//                        payload.get("network").asText(),
//                        "ID_GENERATED",
//                        Map.of("stableMessageId", messageId)
//                );
//
//            return messageId;
//        } catch (Exception e) {
//            throw new RuntimeException("Error generating stableMessageId", e);
//        }
//    }
//}
//
// utils/MessageIdGenerator.java
package com.Project1.IngestionAndValidation.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.TreeMap;
import java.util.Iterator;
import java.util.Map;

@Service
public class MessageIdGenerator {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public String generate(JsonNode payload) {
        try {
            // Normalize JSON by sorting keys before hashing
            String normalized = normalizeJson(payload);

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(normalized.getBytes(StandardCharsets.UTF_8));

            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);

        } catch (Exception e) {
            throw new RuntimeException("Error generating stableMessageId", e);
        }
    }

    // ✅ Ensure stable ordering of fields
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
