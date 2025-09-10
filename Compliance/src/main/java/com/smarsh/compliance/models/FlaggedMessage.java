package com.smarsh.compliance.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

// FlaggedMessage.java (PostgreSQL)
@Entity
@Table(name = "flagged_messages")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FlaggedMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String messageId;
    private String network;
    private String content;
    private String violatedPolicy;
    private String severity;
    private Instant timestamp = Instant.now();

    private String policyId; // Add this field

    public String getPolicyId() { return policyId; }
    public void setPolicyId(String policyId) { this.policyId = policyId; }




    public FlaggedMessage(String messageId, String network, String description, Object severity) {
        this.messageId = messageId;
        this.network = network;
        this.violatedPolicy = description;
        this.severity = severity.toString();
    }
}