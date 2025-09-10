package com.smarsh.compliance.models;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Document(indexName = "canonical-messages")
public class MessageDocument {
    @Id
    private String id;

    private String network;

    private Content content; // <-- instead of String

    public String getTenantId() {
        return content != null ? content.getSubject() : null;
    }

    public Instant getTimestamp() {
        return Instant.now(); // Placeholder, replace with actual timestamp logic if available
    }

    public String getBody() {
        return content != null ? content.getBody() : null;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Content {
        private String body;
        private String subject;
    }
}

 