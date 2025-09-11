package com.Project1.IngestionAndValidation.services;

import com.Project1.IngestionAndValidation.Models.ProcessedMessage;
import com.Project1.IngestionAndValidation.context.ProcessingContext;
import com.Project1.IngestionAndValidation.events.AuditEvent;
import com.Project1.IngestionAndValidation.events.AuditEventPublisher;
import com.Project1.IngestionAndValidation.exceptions.*;
import com.Project1.IngestionAndValidation.messaging.MessagePublisher;
import com.Project1.IngestionAndValidation.repository.ProcessedMessageRepository;
import com.Project1.IngestionAndValidation.storage.S3StorageService;
import com.Project1.IngestionAndValidation.storage.StorageService;
import com.Project1.IngestionAndValidation.utils.factory.MessageIdGenerator;
import com.Project1.IngestionAndValidation.Validation.strategy.ValidationContext;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class MessageProcessingService {
    private final ProcessedMessageRepository messageRepository;
    private final ValidationContext validationContext;
    private final MessageIdGenerator messageIdGenerator;
    private final StorageService storageService;
    private final MessagePublisher messagePublisher;
    private final AuditEventPublisher auditPublisher;
    private final ObjectMapper objectMapper;


    @Retryable(value = {StorageException.class}, maxAttempts = 3, backoff = @Backoff(delay = 1000))
    public String processPayload(String rawPayload, String network) {
        ProcessingContext context = new ProcessingContext(rawPayload);

        try {
            // Step 1: Parse and validate JSON structure
            JsonNode payload = parsePayload(rawPayload, context);
            context.setPayload(payload);

            // Ensure network is set if missing in payload
            if (!payload.hasNonNull("network")) {
                ((ObjectNode) payload).put("network", network);
            }

            // Step 2: Generate stable ID
            String stableId = generateStableId(payload, context);
            context.setStableId(stableId);

            publishAuditEvent("INGESTION_STARTED", "SUCCESS", "Payload received", context);

            // Step 3: Check for duplicates
            checkForDuplicates(stableId, context);

            // Step 4: Validate message content
            validateMessage(payload, context);

            // Step 5: Store message
            storeMessage(stableId, rawPayload, payload, context);

            // Step 6: Upload to S3
            uploadToStorage(stableId, rawPayload, context);

            // Step 7: Publish to downstream services
            publishMessage(payload, stableId, context);

            publishAuditEvent("INGESTION_SUCCEEDED", "SUCCESS", "Processing completed", context);

            return stableId;

        } catch (DuplicateMessageException e) {
            publishAuditEvent("DUPLICATE_DETECTED", "FAILED", e.getMessage(), context);
            throw e;
        } catch (ValidationException e) {
            publishAuditEvent("VALIDATION_FAILED", "FAILED", e.getMessage(), context);
            throw e;
        } catch (Exception e) {
            publishAuditEvent("PROCESSING_FAILED", "FAILED", "Unexpected error: " + e.getMessage(), context);
            throw new MessageProcessingException("Processing failed", "INTERNAL_ERROR", context, e) {};
        }
    }

    //
//    @Retryable(value = {StorageException.class}, maxAttempts = 3, backoff = @Backoff(delay = 1000))
//    public String processPayload(String rawPayload,String network) {
//        ProcessingContext context = new ProcessingContext(rawPayload);
//
//        try {
//            // Step 1: Parse and validate JSON structure
//            JsonNode payload = parsePayload(rawPayload, context);
//            context.setPayload(payload);
//
//            // Step 2: Generate stable ID
//            String stableId = generateStableId(payload, context);
//            context.setStableId(stableId);
//
//            publishAuditEvent("INGESTION_STARTED", "SUCCESS", "Payload received", context);
//
//            // Step 3: Check for duplicates
//            checkForDuplicates(stableId, context);
//
//            // Step 4: Validate message content
//            validateMessage(payload, context);
//
//            // Step 5: Store message
//            storeMessage(stableId, rawPayload, payload, context);
//
//            // Step 6: Upload to S3
//            uploadToStorage(stableId, rawPayload, context);
//
//            // Step 7: Publish to downstream services
//            publishMessage(payload, stableId, context);
//
//            publishAuditEvent("INGESTION_SUCCEEDED", "SUCCESS", "Processing completed", context);
//
//            return stableId;
//
//        } catch (DuplicateMessageException e) {
//            publishAuditEvent("DUPLICATE_DETECTED", "FAILED", e.getMessage(), context);
//            throw e;
//        } catch (ValidationException e) {
//            publishAuditEvent("VALIDATION_FAILED", "FAILED", e.getMessage(), context);
//            throw e;
//        } catch (Exception e) {
//            publishAuditEvent("PROCESSING_FAILED", "FAILED", "Unexpected error: " + e.getMessage(), context);
//            throw new MessageProcessingException("Processing failed", "INTERNAL_ERROR", context, e) {};
//        }
//    }
//
    private JsonNode parsePayload(String rawPayload, ProcessingContext context) {
        try {
            return objectMapper.readTree(rawPayload);
        } catch (JsonProcessingException e) {
            throw new ValidationException("Invalid JSON payload", context, e);
        }
    }

    private String generateStableId(JsonNode payload, ProcessingContext context) {
        try {
            return messageIdGenerator.generate(payload);
        } catch (Exception e) {
            throw new MessageProcessingException("Failed to generate message ID", "ID_GENERATION_ERROR", context, e) {};
        }
    }

    private void checkForDuplicates(String stableId, ProcessingContext context) {
        if (messageRepository.isDuplicate(stableId)) {
            throw new DuplicateMessageException(stableId, context);
        }
        publishAuditEvent("DUPLICATE_CHECK_PASSED", "SUCCESS", "Message is unique", context);
    }

    private void validateMessage(JsonNode payload, ProcessingContext context) {
        try {
            validationContext.validate(payload);
            publishAuditEvent("VALIDATION_SUCCEEDED", "SUCCESS", "Payload validated", context);
        } catch (ValidationException e) {
            throw e;
        }
    }

    private void storeMessage(String stableId, String rawPayload, JsonNode payload, ProcessingContext context) {
        try {
            ProcessedMessage message = ProcessedMessage.builder()
                    .stableId(stableId)
                    .tenantId(payload.path("tenantId").asText())
                    .network(payload.path("network").asText())
                    .rawPayload(rawPayload)
                    .build();

            messageRepository.save(message);
            publishAuditEvent("MESSAGE_STORED", "SUCCESS", "Message saved to database", context);
        } catch (Exception e) {
            throw new StorageException("Failed to store message", context, e);
        }
    }
//
//    private void uploadToStorage(String stableId, String payload, ProcessingContext context) {
//        try {
//            String s3Key = storageService.store(stableId, payload);
//            publishAuditEvent("RAW_DATA_UPLOADED", "SUCCESS", "Uploaded to S3: " + s3Key, context);
//        } catch (Exception e) {
//            throw new StorageException("Failed to upload to S3", context, e);
//        }
//    }
private void uploadToStorage(String stableId, String payload, ProcessingContext context) {
    try {
        // Use network field from context (email/slack/etc.)
        String network = context.getPayload().path("network").asText("misc");

        // Store in S3 under ingestion/{network}/...
        String s3Key = ((S3StorageService) storageService)
                .store(stableId, payload, "ingestion", network);

        publishAuditEvent(
                "RAW_DATA_UPLOADED",
                "SUCCESS",
                "Uploaded to S3: " + s3Key,
                context
        );
    } catch (Exception e) {
        throw new StorageException("Failed to upload to S3", context, e);
    }
}



    private void publishMessage(JsonNode payload, String stableId, ProcessingContext context) {
        try {
            if (payload instanceof ObjectNode) {
                ((ObjectNode) payload).put("stableId", stableId);
            }
            messagePublisher.publishToNormalizer(payload);
            publishAuditEvent("MESSAGE_PUBLISHED", "SUCCESS", "Sent to normalizer", context);
        } catch (Exception e) {
            throw new MessagePublishingException("Failed to publish message", context, e);
        }
    }

    private void publishAuditEvent(String action, String status, String details, ProcessingContext context) {
        AuditEvent event = AuditEvent.builder()
                .serviceName("IngestionAndValidation")
                .action(action)
                .status(status)
                .details(buildAuditDetails(details, context))
                .timestamp(Instant.now())
                .build();

        auditPublisher.publishEvent(event);
    }

    private String buildAuditDetails(String details, ProcessingContext context) {
        StringBuilder sb = new StringBuilder(details);
        if (context.getStableId() != null) {
            sb.append(", stableId: ").append(context.getStableId());
        }
        if (context.getPayload() != null) {
            sb.append(", tenantId: ").append(context.getPayload().path("tenantId").asText());
            sb.append(", network: ").append(context.getPayload().path("network").asText());
        }
        return sb.toString();
    }

//    @Recover
//    public String recover(StorageException ex, String rawPayload) {
//        log.warn("Duplicate message detected, stableId={}, skipping. Error={}",
//                ex.getStableId(), ex.getMessage());
//        return null;
//    }

    @Recover
    public String recover(StorageException ex, String rawPayload, String network) {
        log.warn("Recovering from StorageException for network={}, error={}", network, ex.getMessage());
        return null; // fallback
    }


    public void rollbackProcessing(String stableId) {
        try {
            messageRepository.findByStableId(stableId)
                    .ifPresent(msg -> messageRepository.deleteById(msg.getId()));

        } catch (Exception e) {
            log.error("Failed to rollback processing for the stableId: " + stableId, e);
        }
    }
}