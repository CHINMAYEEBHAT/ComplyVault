////package com.project_1.normalizer.kafka;
////
////import com.fasterxml.jackson.core.JsonProcessingException;
////import com.fasterxml.jackson.databind.ObjectMapper;
////import com.project_1.normalizer.model.CanonicalMessage;
////import com.project_1.normalizer.dto.AuditEventDTO;
////import lombok.extern.slf4j.Slf4j;
////import org.springframework.kafka.core.KafkaTemplate;
////import org.springframework.stereotype.Service;
//////
//////@Slf4j
//////@Service
//////public class ComplianceProducer {
//////
//////    private final KafkaTemplate<String, Object> kafkaTemplate;
//////    private final ObjectMapper objectMapper;
//////
//////    private final String complianceTopic = "compliance-topic";
//////    private final String auditTopic = "audit-topic";
//////
//////    public ComplianceProducer(KafkaTemplate<String, Object> kafkaTemplate, ObjectMapper objectMapper) {
//////        this.kafkaTemplate = kafkaTemplate;
//////        this.objectMapper = objectMapper;
//////    }
//////
//////    // ✅ Send normalized message to compliance pipeline
//////    public void sendComplianceMessage(CanonicalMessage message) {
//////        try {
//////            // we still serialize CanonicalMessage to JSON string if required by downstream
//////            String jsonMessage = objectMapper.writeValueAsString(message);
//////            kafkaTemplate.send(complianceTopic, message.getTenantId(), jsonMessage);
//////            log.info("✅ Sent compliance message to Kafka [{}]: {}", complianceTopic, jsonMessage);
//////        } catch (JsonProcessingException e) {
//////            throw new RuntimeException("Error serializing CanonicalMessage", e);
//////        }
//////    }
//////
//////    // ✅ Send audit event (DTO) to audit-topic
//////    public void sendAuditEvent(AuditEventDTO event) {
//////        // DO NOT pre-serialize → let JsonSerializer add type headers
//////        kafkaTemplate.send(auditTopic, event);
//////        log.info("✅ Sent audit event to Kafka [{}]: {}", auditTopic, event);
//////    }
//////}
////@Slf4j
////@Service
////public class ComplianceProducer {
////
////    private final KafkaTemplate<String, Object> kafkaTemplate;
////
////    private final String complianceTopic = "compliance-topic";
////    private final String auditTopic = "audit-topic";
////
////    public ComplianceProducer(KafkaTemplate<String, Object> kafkaTemplate) {
////        this.kafkaTemplate = kafkaTemplate;
////    }
////
////    // Send normalized message to compliance pipeline
////    public void sendComplianceMessage(CanonicalMessage message) {
////        kafkaTemplate.send(complianceTopic, message.getTenantId(), message);
////        log.info("✅ Sent compliance message to Kafka [{}]: {}", complianceTopic, message);
////    }
////
////    // Send audit event (DTO) to audit-topic
////    public void sendAuditEvent(AuditEventDTO event) {
////        kafkaTemplate.send(auditTopic, event);
////        log.info("✅ Sent audit event to Kafka [{}]: {}", auditTopic, event);
////    }
////}
////package com.project_1.normalizer.kafka;
////
////import com.project_1.normalizer.model.CanonicalMessage;
////import com.project_1.normalizer.dto.AuditEventDTO;
////import lombok.extern.slf4j.Slf4j;
////import org.springframework.kafka.core.KafkaTemplate;
////import org.springframework.stereotype.Service;
////
////import lombok.RequiredArgsConstructor;
////
////@Slf4j
////@Service
////@RequiredArgsConstructor
////public class ComplianceProducer {
////
////    private final KafkaTemplate<String, CanonicalMessage> canonicalKafkaTemplate;
////    private final KafkaTemplate<String, AuditEventDTO> auditKafkaTemplate;
////
////    private static final String COMPLIANCE_TOPIC = "compliance-topic";
////    private static final String AUDIT_TOPIC = "audit-topic";
////
////    public void sendComplianceMessage(CanonicalMessage message) {
////        canonicalKafkaTemplate.send(COMPLIANCE_TOPIC, message.getMessageId(), message);
////        log.info("✅ Sent compliance message to Kafka [{}]: {}", COMPLIANCE_TOPIC, message);
////    }
////
////    public void sendAuditEvent(AuditEventDTO event) {
////        auditKafkaTemplate.send(AUDIT_TOPIC, event.getServiceName(), event);
////        log.info("✅ Sent audit event to Kafka [{}]: {}", AUDIT_TOPIC, event);
////    }
////}
////package com.project_1.normalizer.kafka;
////
////import com.project_1.normalizer.model.CanonicalMessage;
////import com.project_1.normalizer.dto.AuditEventDTO;
////import lombok.extern.slf4j.Slf4j;
////import org.springframework.beans.factory.annotation.Qualifier;
////import org.springframework.kafka.core.KafkaTemplate;
////import org.springframework.stereotype.Service;
////
////@Slf4j
////@Service
////public class ComplianceProducer {
////
////    private final KafkaTemplate<String, CanonicalMessage> canonicalKafkaTemplate;
////    private final KafkaTemplate<String, AuditEventDTO> auditKafkaTemplate;
////
////    private static final String COMPLIANCE_TOPIC = "compliance-topic";
////    private static final String AUDIT_TOPIC = "audit-topic";
////
////    public ComplianceProducer(
////            @Qualifier("canonicalKafkaTemplate") KafkaTemplate<String, CanonicalMessage> canonicalKafkaTemplate,
////            @Qualifier("auditKafkaTemplate") KafkaTemplate<String, AuditEventDTO> auditKafkaTemplate
////    ) {
////        this.canonicalKafkaTemplate = canonicalKafkaTemplate;
////        this.auditKafkaTemplate = auditKafkaTemplate;
////    }
////
////    public void sendComplianceMessage(CanonicalMessage message) {
////        canonicalKafkaTemplate.send(COMPLIANCE_TOPIC, message.getMessageId(), message);
////        log.info("✅ Sent compliance message to Kafka [{}]: {}", COMPLIANCE_TOPIC, message);
////    }
////
////    public void sendAuditEvent(AuditEventDTO event) {
////        auditKafkaTemplate.send(AUDIT_TOPIC, event.getServiceName(), event);
////        log.info("✅ Sent audit event to Kafka [{}]: {}", AUDIT_TOPIC, event);
////    }
////}
//package com.project_1.normalizer.kafka;
//
//import com.project_1.normalizer.model.CanonicalMessage;
//import com.project_1.normalizer.dto.AuditEventDTO;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.kafka.core.KafkaTemplate;
//import org.springframework.stereotype.Service;
//
//@Slf4j
//@Service
//public class ComplianceProducer {
//
//    private final KafkaTemplate<String, CanonicalMessage> canonicalKafkaTemplate;
//    private final KafkaTemplate<String, AuditEventDTO> auditKafkaTemplate;
//
//    private static final String COMPLIANCE_TOPIC = "compliance-topic";
//    private static final String AUDIT_TOPIC = "audit-topic";
//
//    public ComplianceProducer(
//            @Qualifier("canonicalKafkaTemplate") KafkaTemplate<String, CanonicalMessage> canonicalKafkaTemplate,
//            @Qualifier("auditKafkaTemplate") KafkaTemplate<String, AuditEventDTO> auditKafkaTemplate) {
//        this.canonicalKafkaTemplate = canonicalKafkaTemplate;
//        this.auditKafkaTemplate = auditKafkaTemplate;
//    }
//
//    public void sendComplianceMessage(CanonicalMessage message) {
//        canonicalKafkaTemplate.send(COMPLIANCE_TOPIC, message.getMessageId(), message);
//        log.info("✅ Sent compliance message to Kafka [{}]: {}", COMPLIANCE_TOPIC, message);
//    }
//
//    public void sendAuditEvent(AuditEventDTO event) {
//        auditKafkaTemplate.send(AUDIT_TOPIC, event.getServiceName(), event);
//        log.info("✅ Sent audit event to Kafka [{}]: {}", AUDIT_TOPIC, event);
//    }
//}
//
//
// File: normalizer/kafka/ComplianceProducer.java
package com.project_1.normalizer.kafka;

import com.project_1.normalizer.model.CanonicalMessage;
import com.project_1.normalizer.dto.AuditEventDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
public class ComplianceProducer {

    private final KafkaTemplate<String, CanonicalMessage> canonicalKafkaTemplate;
    private final KafkaTemplate<String, AuditEventDTO> auditKafkaTemplate;

    private static final String COMPLIANCE_TOPIC = "compliance-topic";
    private static final String AUDIT_TOPIC = "audit-topic";

    public ComplianceProducer(
            @Qualifier("canonicalKafkaTemplate") KafkaTemplate<String, CanonicalMessage> canonicalKafkaTemplate,
            @Qualifier("auditKafkaTemplate") KafkaTemplate<String, AuditEventDTO> auditKafkaTemplate
    ) {
        this.canonicalKafkaTemplate = canonicalKafkaTemplate;
        this.auditKafkaTemplate = auditKafkaTemplate;
    }

    public void sendComplianceMessage(CanonicalMessage message) {
        if (message == null || message.getMessageId() == null) return;

        CompletableFuture<SendResult<String, CanonicalMessage>> future =
                canonicalKafkaTemplate.send(COMPLIANCE_TOPIC, message.getMessageId(), message);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("✅ Sent compliance message to Kafka [{}]: {}", COMPLIANCE_TOPIC, message);
            } else {
                log.error("❌ Failed to send compliance message [{}]: {}", COMPLIANCE_TOPIC, message, ex);
            }
        });
    }

    public void sendAuditEvent(AuditEventDTO event) {
        if (event == null || event.getServiceName() == null) return;

        CompletableFuture<SendResult<String, AuditEventDTO>> future =
                auditKafkaTemplate.send(AUDIT_TOPIC, event.getServiceName(), event);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("✅ Sent audit event to Kafka [{}]: {}", AUDIT_TOPIC, event);
            } else {
                log.error("❌ Failed to send audit event [{}]: {}", AUDIT_TOPIC, event, ex);
            }
        });
    }
}