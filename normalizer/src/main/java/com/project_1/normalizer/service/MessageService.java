//package com.project_1.normalizer.service;
//
//import com.fasterxml.jackson.databind.JsonNode;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.project_1.normalizer.dto.AuditEventDTO;
//import com.project_1.normalizer.model.CanonicalMessage;
//import com.project_1.normalizer.model.UniqueId;
//import com.project_1.normalizer.repository.UniqueIdRepository;
//import com.project_1.normalizer.util.MessageAdapterFactory;
//import com.project_1.normalizer.util.adapters.MessageAdapter;
//import com.project_1.normalizer.kafka.ComplianceProducer;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//
//import java.io.IOException;
//import java.time.Instant;
//import java.util.List;
//
//@Slf4j
//@Service
//public class MessageService {
//
//    private final ObjectMapper objectMapper = new ObjectMapper();
//    private final MessageAdapterFactory messageAdapterFactory;
//    private final List<StorageService> storageServices;
//    private final ProducerService producerService;
//    private final UniqueIdRepository uniqueIdRepository;
//    private final ComplianceProducer complianceProducer;
//
//    public MessageService(
//            MessageAdapterFactory messageAdapterFactory,
//            List<StorageService> storageServices,
//            ProducerService producerService,
//            UniqueIdRepository uniqueIdRepository,
//            ComplianceProducer complianceProducer
//    ) {
//        this.messageAdapterFactory = messageAdapterFactory;
//        this.storageServices = storageServices;
//        this.producerService = producerService;
//        this.uniqueIdRepository = uniqueIdRepository;
//        this.complianceProducer = complianceProducer;
//    }
//
////    public CanonicalMessage processMessage(String json) throws IOException {
////        JsonNode root = objectMapper.readTree(json);
////        String network = root.get("network").asText();
////
////        MessageAdapter adapter = messageAdapterFactory.getAdapter(network);
////        CanonicalMessage message = adapter.map(root);
////
////        // ✅ Audit: Canonicalized
////        sendAudit("CANONICALIZED", "SUCCESS",
////                "Payload normalized for tenant=" + message.getTenantId(),
////                message.getMessageId());
////
////        // Store to Mongo/Elastic/etc.
////        storageServices.forEach(storage -> storage.store(message, json));
////
////        // ✅ Audit: Stored
////        sendAudit("STORED", "SUCCESS",
////                "Message stored successfully in storage services",
////                message.getMessageId());
////
////        // Push to compliance pipeline
////        producerService.sendMessage(message);
////
////        // Save uniqueId
////        uniqueIdRepository.save(new UniqueId(message.getMessageId()));
////
////        // ✅ Audit: Pipelined
////        sendAudit("PIPELINED", "SUCCESS",
////                "Message sent to compliance pipeline",
////                message.getMessageId());
////
////        return message;
////    }
////
////    // 🔹 Helper to send audit event
////    private void sendAudit(String action, String status, String details, String messageId) {
////        AuditEventDTO event = new AuditEventDTO(
////                "NormalizerApp",   // performedBy
////                action,            // eventType
////                status,            // SUCCESS / FAILED
////                details,           // details
////                Instant.now(),
////                messageId
////        );
////
////        complianceProducer.sendAuditEvent(event);
////        log.info("📤 Published Audit Event to Kafka: {}", event);
////    }
//public CanonicalMessage processMessage(String json) throws IOException {
//    JsonNode root = objectMapper.readTree(json);
//    String network = root.path("network").asText();
//
//    MessageAdapter adapter = messageAdapterFactory.getAdapter(network);
//    CanonicalMessage message = adapter.map(root);
//
//    // Duplicate check
//    if (uniqueIdRepository.existsById(message.getMessageId())) {
//        sendAudit("DUPLICATE", "FAILED", "Message already processed", message.getMessageId());
//        log.warn("Duplicate message detected: {}", message.getMessageId());
//        return message;
//    }
//
//    // Audit: Canonicalized
//    sendAudit("CANONICALIZED", "SUCCESS",
//            "Payload normalized for tenant=" + message.getTenantId(),
//            message.getMessageId());
//
//    // Store message
//    storageServices.forEach(storage -> storage.store(message, json));
//
//    // Audit: Stored
//    sendAudit("STORED", "SUCCESS",
//            "Message stored successfully in storage services",
//            message.getMessageId());
//
//    // Send to compliance
//    producerService.sendMessage(message);
//
//    // Save uniqueId
//    uniqueIdRepository.save(new UniqueId(message.getMessageId()));
//
//    // Audit: Pipelined
//    sendAudit("PIPELINED", "SUCCESS",
//            "Message sent to compliance pipeline",
//            message.getMessageId());
//
//    return message;
//}
//    private void sendAudit(String action, String status, String details, String messageId) {
//        AuditEventDTO event = new AuditEventDTO(
//                "NormalizerApp",   // performedBy
//                action,            // eventType
//                status,            // SUCCESS / FAILED
//                details,           // details
//                Instant.now(),
//                messageId
//        );
//
//        complianceProducer.sendAuditEvent(event);
//        log.info("📤 Published Audit Event to Kafka: {}", event);
//    }
//
//}
package com.project_1.normalizer.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project_1.normalizer.exception.MessageProcessingException;
import com.project_1.normalizer.model.CanonicalMessage;
import com.project_1.normalizer.model.UniqueId;
import com.project_1.normalizer.repository.UniqueIdRepository;
import com.project_1.normalizer.service.audit.AuditService;
import com.project_1.normalizer.service.metrics.MetricsService;
import com.project_1.normalizer.service.pipeline.MessageProcessingContext;
import com.project_1.normalizer.service.pipeline.MessageProcessingPipeline;
import com.project_1.normalizer.util.MessageAdapterFactory;
import com.project_1.normalizer.util.adapters.MessageAdapter;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageService {
    @Autowired
    private List<ElasticStorageService> storageService;
    private final ObjectMapper objectMapper;
    private final MessageAdapterFactory messageAdapterFactory;
    private final MessageProcessingPipeline processingPipeline;
    private final ProducerService producerService;
    private final UniqueIdRepository uniqueIdRepository;
    private final AuditService auditService;
    private final MetricsService metricsService;

    public CanonicalMessage processMessage(String json) throws IOException {
        Timer.Sample timer = metricsService.startTimer("message.processing.time");

        try {
            JsonNode root = objectMapper.readTree(json);
            String network = root.path("network").asText();

            // Canonicalization
            MessageAdapter adapter = messageAdapterFactory.getAdapter(network);
            CanonicalMessage message = adapter.map(root);

            // Duplicate check
            if (uniqueIdRepository.existsById(message.getMessageId())) {
                auditService.logEvent("DUPLICATE", "FAILED", "Message already processed", message.getMessageId());
                log.warn("Duplicate message detected: {}", message.getMessageId());
                return message;
            }
            // Store canonical message in Elasticsearch
            storageService.forEach(storage -> storage.store(message, json));

            auditService.logEvent("STORED", "SUCCESS",
                    "Message stored successfully in storage services",
                    message.getMessageId());


            auditService.logEvent("CANONICALIZED", "SUCCESS",
                    "Payload normalized for tenant=" + message.getTenantId(),
                    message.getMessageId());

            // Create processing context
            MessageProcessingContext context = new MessageProcessingContext();
            context.setRawMessage(json);
            context.setCanonicalMessage(message);
            context.setNetwork(network);
            context.setMessageId(message.getMessageId());

            // Process through pipeline
            processingPipeline.processMessage(context);

            // Send to compliance
            producerService.sendMessage(message);

            // Save unique ID
            uniqueIdRepository.save(new UniqueId(message.getMessageId()));

            auditService.logEvent("PIPELINED", "SUCCESS",
                    "Message sent to compliance pipeline", message.getMessageId());

            metricsService.incrementCounter("messages.processed.success", "network", network);

            return message;

        } catch (Exception e) {
            metricsService.incrementCounter("messages.processed.failed", "error", e.getClass().getSimpleName());
            throw new MessageProcessingException("Failed to process message", e);
        } finally {
            timer.stop(metricsService.getTimer("message.processing.time"));
        }
    }
}