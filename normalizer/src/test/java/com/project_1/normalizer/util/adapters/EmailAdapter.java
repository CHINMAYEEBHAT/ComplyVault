package com.project_1.normalizer.util.adapters;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project_1.normalizer.model.CanonicalMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmailAdapterTest {

    private EmailAdapter emailAdapter;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        emailAdapter = new EmailAdapter();
        objectMapper = new ObjectMapper();
    }

    @Test
    void supports_EmailNetwork_ReturnsTrue() {
        assertTrue(emailAdapter.supports("email"));
        assertTrue(emailAdapter.supports("EMAIL"));
    }

    @Test
    void supports_OtherNetwork_ReturnsFalse() {
        assertFalse(emailAdapter.supports("slack"));
        assertFalse(emailAdapter.supports("teams"));
    }

    @Test
    void map_ValidEmailPayload_ReturnsCanonicalMessage() throws Exception {
        // Given
        String jsonPayload = """
            {
                "stableMessageId": "email-123",
                "tenantId": "tenant-001",
                "network": "email",
                "payload": {
                    "from": "sender@example.com",
                    "to": ["recipient@example.com"],
                    "subject": "Test Subject",
                    "body": "Test Body",
                    "sentAt": "2024-01-01T10:00:00Z"
                }
            }
            """;

        JsonNode root = objectMapper.readTree(jsonPayload);

        // When
        CanonicalMessage result = emailAdapter.map(root);

        // Then
        assertNotNull(result);
        assertEquals("email-123", result.getMessageId());
        assertEquals("tenant-001", result.getTenantId());
        assertEquals("email", result.getNetwork());
        assertEquals("Test Subject", result.getContent().getSubject());
        assertEquals("Test Body", result.getContent().getBody());
        assertEquals(2, result.getParticipants().size());
    }
}