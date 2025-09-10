package com.project_1.normalizer.model;

import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import java.time.Instant;
import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
// 🔹 Change this line
@Document(indexName = "canonical-messages")
public class CanonicalMessage {

    @Id  // 🔹 Mark messageId as the unique ID for Elasticsearch
    private String messageId;

    private String tenantId;
    private String network;
    private Instant timestamp;
    private List<Participant> participants;
    private Content content;
    private Context context;
    private Instant createdAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Participant {
        private String id;
        private String role;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Content {
        private String subject;
        private String body;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Context {
        private String team;
        private String channel;
        private String rawReference;
    }
}
