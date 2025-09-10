package com.project_1.normalizer.util.adapters;

import com.fasterxml.jackson.databind.JsonNode;
import com.project_1.normalizer.model.CanonicalMessage;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

@Service
public class SlackAdapter implements MessageAdapter {
    @Override
    public boolean supports(String network) {
        return "slack".equalsIgnoreCase(network);
    }

    @Override
    public CanonicalMessage map(JsonNode root) {
        // Use the null-safe .path() method to avoid NullPointerExceptions
        String messageId = root.path("stableId").asText(); // 🔹 Change this line
        String tenantId = root.path("tenantId").asText();
        String network = root.path("network").asText();

        // Map participants
        CanonicalMessage.Participant user = CanonicalMessage.Participant.builder()
                .role("sender")
                .id(root.path("user").asText())
                .build();

        CanonicalMessage.Participant channel = CanonicalMessage.Participant.builder()
                .role("recipient")
                .id(root.path("channel").asText())
                .build();

        List<CanonicalMessage.Participant> participants = Arrays.asList(user, channel);

        // Map content
        CanonicalMessage.Content content = CanonicalMessage.Content.builder()
                .subject(root.path("team").asText() + " " + root.path("channel").asText())
                .body(root.path("text").asText())
                .build();

        // Map context
        CanonicalMessage.Context context = CanonicalMessage.Context.builder()
                .team(root.path("team").asText())
                .channel(root.path("channel").asText())
                .rawReference(root.path("rawReference").asText())
                .build();

        return CanonicalMessage.builder()
                .messageId(messageId)
                .tenantId(tenantId)
                .network(network)
                .timestamp(Instant.parse(root.path("timestamp").asText()))
                .participants(participants)
                .content(content)
                .context(context)
                .build();
    }
}