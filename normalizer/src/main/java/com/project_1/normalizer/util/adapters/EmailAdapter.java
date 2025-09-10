package com.project_1.normalizer.util.adapters;

import com.fasterxml.jackson.databind.JsonNode;
import com.project_1.normalizer.model.CanonicalMessage;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;


@Service
public class EmailAdapter implements MessageAdapter {
    @Override
    public boolean supports(String network) {
        return "email".equalsIgnoreCase(network);
    }

    @Override
    public CanonicalMessage map(JsonNode root) {
        JsonNode payload = root.path("payload");

        List<CanonicalMessage.Participant> participants = new ArrayList<>();
        participants.add(CanonicalMessage.Participant.builder()
                .role("sender")
                .id(payload.path("from").asText())
                .build());

        payload.path("to").forEach(toNode ->
                participants.add(CanonicalMessage.Participant.builder()
                        .role("recipient")
                        .id(toNode.asText())
                        .build())
        );

        return CanonicalMessage.builder()
                .messageId(root.path("stableId").asText())
                .tenantId(root.path("tenantId").asText())
                .network("email")
                .timestamp(Instant.parse(payload.path("sentAt").asText()))
                .participants(participants)
                .content(CanonicalMessage.Content.builder()
                        .subject(payload.path("subject").asText())
                        .body(payload.path("body").asText())
                        .build())
                .context(CanonicalMessage.Context.builder().build())
                .build();
    }
}

