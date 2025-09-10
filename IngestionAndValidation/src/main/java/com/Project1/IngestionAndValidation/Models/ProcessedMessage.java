package com.Project1.IngestionAndValidation.Models;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "processed_messages")
public class ProcessedMessage {

    @Id
    private String id;          // MongoDB ID

    private String stableId;    // Unique stable message ID
    private String tenantId;    // Tenant
    private String network;     // email/slack/etc.
    private String rawPayload;  // Original JSON payload
}
