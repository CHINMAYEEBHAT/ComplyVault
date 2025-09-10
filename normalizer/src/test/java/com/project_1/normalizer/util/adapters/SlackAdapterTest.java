package com.project_1.normalizer.util.adapters;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project_1.normalizer.model.CanonicalMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SlackAdapterTest {

    private SlackAdapter slackAdapter;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        slackAdapter = new SlackAdapter();
        objectMapper = new ObjectMapper();
    }

    @Test
    void supports_SlackNetwork_ReturnsTrue() {
        assertTrue(slackAdapter.supports("slack"));
        assertTrue(slackAdapter.supports("SLACK"));
    }

    @Test
    void supports_OtherNetwork_ReturnsFalse() {
        assertFalse(slackAdapter.supports("email"));
        assertFalse(slackAdapter.supports("teams"));
    }

    @Test
    void map_ValidSlackPayload_ReturnsCanonicalMessage() throws Exception {
        // Given
        String jsonPayload = """
            {
                "stableId": "slack-123",
                "tenantId": "tenant-001",
                "network": "slack",
                "user": "user123",
                "channel": "general",
                "team": "engineering",
                "text": "Hello, world!",
                "timestamp": "2024-01-01T10:00:00Z",
                "rawReference": "slack-ref-123"
            }
            """;

        JsonNode root = objectMapper.readTree(jsonPayload);

        // When
        CanonicalMessage result = slackAdapter.map(root);

        // Then
        assertNotNull(result);
        assertEquals("slack-123", result.getMessageId());
        assertEquals("tenant-001", result.getTenantId());
        assertEquals("slack", result.getNetwork());
        assertEquals("Hello, world!", result.getContent().getBody());
        assertEquals("engineering general", result.getContent().getSubject());
        assertEquals("engineering", result.getContext().getTeam());
        assertEquals("general", result.getContext().getChannel());
        assertEquals("slack-ref-123", result.getContext().getRawReference());
        assertEquals(2, result.getParticipants().size());
    }

    @Test
    void map_MissingFields_HandlesGracefully() throws Exception {
        // Given
        String jsonPayload = """
            {
                "stableId": "slack-123",
                "network": "slack",
                "timestamp": "2024-01-01T10:00:00Z"
            }
            """;

        JsonNode root = objectMapper.readTree(jsonPayload);

        // When
        CanonicalMessage result = slackAdapter.map(root);

        // Then
        assertNotNull(result);
        assertEquals("slack-123", result.getMessageId());
        assertEquals("", result.getTenantId()); // Missing field returns empty string
        assertEquals("slack", result.getNetwork());
    }
}
