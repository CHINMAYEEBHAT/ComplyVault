////package com.project_1.normalizer.kafka;
////
////import com.fasterxml.jackson.core.JsonProcessingException;
////import com.fasterxml.jackson.databind.JsonNode;
////import com.fasterxml.jackson.databind.ObjectMapper;
////import com.project_1.normalizer.model.CanonicalMessage;
////import com.project_1.normalizer.service.MessageService;
////import lombok.extern.slf4j.Slf4j;
////import org.springframework.kafka.annotation.EnableKafka;
////import org.springframework.kafka.annotation.KafkaListener;
////import org.springframework.stereotype.Service;
////
////import java.util.Map;
////
////@Slf4j
////@Service
////@EnableKafka
////public class NormalizerConsumer {
////
////    private final ObjectMapper objectMapper = new ObjectMapper();
////    private final MessageService messageService;
////
////    // 🔹 Removed the AuditService from the constructor
////    public NormalizerConsumer(MessageService messageService) {
////        this.messageService = messageService;
////    }
////
////    @KafkaListener(topics = "normalizer-topic", groupId = "normalizer-services")
////    public void consume(String messageJson) {
////        try {
////            log.info("Received Message from Kafka,{}", messageJson);
////            // 🔹 The MessageService now handles all the processing, including auditing.
////            CanonicalMessage message = messageService.processMessage(messageJson);
////            System.out.println(message);
////        } catch (Exception e) {
////            log.error("Failed to process message from Kafka: {}", e.getMessage(), e);
////            // Note: Auditing for this error is now done in a different service or an error handler.
////        }
////    }
////}
////package com.project_1.normalizer.kafka;
////
////import com.project_1.normalizer.model.CanonicalMessage;
////import lombok.extern.slf4j.Slf4j;
////import org.springframework.kafka.annotation.KafkaListener;
////import org.springframework.stereotype.Service;
////
////@Slf4j
////@Service
////public class NormalizerConsumer {
////
////    private final ComplianceProducer complianceProducer;
////
////    public NormalizerConsumer(ComplianceProducer complianceProducer) {
////        this.complianceProducer = complianceProducer;
////    }
////
////    @KafkaListener(topics = "normalizer-topic", groupId = "normalizer-services")
////    public void consume(CanonicalMessage message) {
////        log.info("✅ Received CanonicalMessage: {}", message);
////
////        // Example: Send to compliance
////        complianceProducer.sendComplianceMessage(message);
////
////        // Example: Send audit event
////        complianceProducer.sendAuditEvent(
////                new com.project_1.normalizer.dto.AuditEventDTO(
////                        java.util.UUID.randomUUID().toString(),
////                        message.getMessageId(),
////                        message.getTenantId(),
////                        "NORMALIZED",
////                        java.time.Instant.now(),
////                        "Message processed by Normalizer"
////                )
////        );
////    }
////}
//package com.project_1.normalizer.kafka;
//
//import com.project_1.normalizer.model.CanonicalMessage;
//import com.project_1.normalizer.dto.AuditEventDTO;
//import com.project_1.normalizer.service.ElasticStorageService;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.kafka.annotation.KafkaListener;
//import org.springframework.stereotype.Service;
//
//import java.time.Instant;
//import java.util.UUID;
////@Slf4j
////@Service
////public class NormalizerConsumer {
////
////    private final ComplianceProducer complianceProducer;
////    private final ElasticStorageService elasticStorageService;
////
////    public NormalizerConsumer(ComplianceProducer complianceProducer,
////                              ElasticStorageService elasticStorageService) {
////        this.complianceProducer = complianceProducer;
////        this.elasticStorageService = elasticStorageService;
////    }
////
////    @KafkaListener(topics = "normalizer-topic", groupId = "normalizer-services")
////    public void consume(CanonicalMessage message) {
////        log.info("✅ Received CanonicalMessage: {}", message);
////
////        // 1️⃣ Store in Elasticsearch
////        elasticStorageService.store(message, "raw message content"); // you can replace with actual raw content
////
////        // 2️⃣ Send to compliance topic
////        complianceProducer.sendComplianceMessage(message);
////
////        // 3️⃣ Build and send audit event
////        AuditEventDTO auditEvent = AuditEventDTO.builder()
////                .serviceName("normalizer-service")
////                .action("processed_message")
////                .status("SUCCESS")
////                .details("Message processed for tenant " + message.getTenantId())
////                .timestamp(java.time.Instant.now())
////                .build();
////
////        complianceProducer.sendAuditEvent(auditEvent);
////    }
////}
//@Slf4j
//@Service
//public class NormalizerConsumer {
//
//    private final ComplianceProducer complianceProducer;
//    private final ElasticStorageService elasticStorageService;  // inject it
//
//    public NormalizerConsumer(
//            ComplianceProducer complianceProducer,
//            ElasticStorageService elasticStorageService
//    ) {
//        this.complianceProducer = complianceProducer;
//        this.elasticStorageService = elasticStorageService;
//    }
//
//    @KafkaListener(topics = "normalizer-topic", groupId = "normalizer-services")
//    public void consume(CanonicalMessage message) {
//        log.info("✅ Received CanonicalMessage: {}", message);
//
//        // 1️⃣ Store in Elasticsearch
//        elasticStorageService.store(message, null); // pass raw if needed
//
//        // 2️⃣ Send to compliance topic
//        complianceProducer.sendComplianceMessage(message);
//
//        // 3️⃣ Send audit event
//        AuditEventDTO auditEvent = AuditEventDTO.builder()
//                .serviceName("normalizer-service")
//                .action("processed_message")
//                .status("SUCCESS")
//                .details("Message processed for tenant " + message.getTenantId())
//                .timestamp(Instant.now())
//                .build();
//        complianceProducer.sendAuditEvent(auditEvent);
//    }
//}
//
//package com.project_1.normalizer.kafka;
//
//import com.project_1.normalizer.dto.AuditEventDTO;
//import com.project_1.normalizer.model.CanonicalMessage;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.kafka.annotation.KafkaListener;
//import org.springframework.stereotype.Service;
//
//import java.time.Instant;
//
//@Slf4j
//@Service
//@RequiredArgsConstructor
//public class NormalizerConsumer {
//
//    private final ComplianceProducer complianceProducer;
//
//    @KafkaListener(topics = "normalizer-topic", groupId = "normalizer-services")
//    public void consume(CanonicalMessage message) {
//        log.info("✅ Received CanonicalMessage: {}", message);
//
//        // 1️⃣ Send to compliance topic
//        complianceProducer.sendComplianceMessage(message);
//
//        // 2️⃣ Build and send audit event
//        AuditEventDTO auditEvent = new AuditEventDTO(
//                "normalizer-service",
//                "processed_message",
//                "SUCCESS",
//                "Message processed for tenant " + message.getTenantId(),
//                Instant.now(),
//                message.getMessageId()
//        );
//        complianceProducer.sendAuditEvent(auditEvent);
//    }
//}
//package com.project_1.normalizer.kafka;
//
//import com.project_1.normalizer.dto.AuditEventDTO;
//import com.project_1.normalizer.model.CanonicalMessage;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.kafka.annotation.KafkaListener;
//import org.springframework.stereotype.Service;
//
//import java.time.Instant;
//
//@Slf4j
//@Service
//@RequiredArgsConstructor
//public class NormalizerConsumer {
//
//    private final ComplianceProducer complianceProducer;
//
//    // Use the KafkaListener container factory we configured for CanonicalMessage
//    @KafkaListener(
//            topics = "normalizer-topic",
//            groupId = "normalizer-services",
//            containerFactory = "kafkaListenerContainerFactory"
//    )
//    public void consume(CanonicalMessage message) {
//        log.info("✅ Received CanonicalMessage: {}", message);
//
//        // 1️⃣ Send to compliance topic
//        complianceProducer.sendComplianceMessage(message);
//
//        // 2️⃣ Build and send audit event (similar to IngestionAndValidation)
//        AuditEventDTO auditEvent = new AuditEventDTO(
//                "normalizer-service",
//                "processed_message",
//                "SUCCESS",
//                "Message processed for tenant " + message.getTenantId(),
//                Instant.now(),
//                message.getMessageId(),
//                message.getTenantId(),
//                message.getNetwork(),
//                message.getMessageId()
//        );
//
//        complianceProducer.sendAuditEvent(auditEvent);
//    }
//}
package com.project_1.normalizer.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project_1.normalizer.model.CanonicalMessage;
import com.project_1.normalizer.service.MessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
public class NormalizerConsumer {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final MessageService messageService;

    public NormalizerConsumer(MessageService messageService) {
        this.messageService = messageService;
    }

    @KafkaListener(topics = "normalizer-topic", groupId = "normalizer-services")
    public void consume(String messageJson) { // 🔹 Change the parameter type back to String
        JsonNode root = null;
        try {
            log.info("Received Message from Kafka, {}", messageJson);

            // 🔹 Manually parse the JSON string here
            root = objectMapper.readTree(messageJson);

            // The MessageService now handles all the processing, including auditing.
            CanonicalMessage message = messageService.processMessage(messageJson);
            System.out.println(message);

        } catch (Exception e) {
            log.error("Failed to process message from Kafka: {}", e.getMessage(), e);
        }
    }
}


