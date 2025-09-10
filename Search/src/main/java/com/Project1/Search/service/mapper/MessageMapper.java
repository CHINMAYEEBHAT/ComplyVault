package com.Project1.Search.service.mapper;

import com.Project1.Search.model.Message;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class MessageMapper {

    private final ObjectMapper objectMapper;

    public MessageMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public Message fromJson(String payload) throws Exception {
        JsonNode node = objectMapper.readTree(payload);

        return Message.builder()
                .messageId(node.path("messageId").asText(null))
                .tenantId(node.path("tenantId").asText(null))
                .network(node.path("network").asText(null))
                .timestamp(node.path("timestamp").isNumber() ? Instant.ofEpochSecond(node.get("timestamp").asLong()) : null)
                .participants(objectMapper.readerForListOf(Message.Participant.class).readValue(node.get("participants")))
                .content(objectMapper.convertValue(node.get("content"), Message.Content.class))
                .context(objectMapper.convertValue(node.get("context"), Message.Context.class))
                .createdAt(node.path("createdAt").isNumber() ? Instant.ofEpochSecond(node.get("createdAt").asLong()) : null)
                .flagged(node.path("flagged").asBoolean(false))
                .flagInfo(node.path("flagInfo").isNull() ? null : objectMapper.convertValue(node.get("flagInfo"), Message.FlagInfo.class))
                .build();
    }
}
