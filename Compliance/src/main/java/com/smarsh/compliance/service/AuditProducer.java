package com.smarsh.compliance.service;

import com.smarsh.compliance.dto.AuditEventDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditProducer {

    private final KafkaTemplate<String, AuditEventDTO> kafkaTemplate;
    private static final String TOPIC = "audit-topic";

    public void sendAudit(String serviceName, String action, String status, String details) {
        AuditEventDTO event = new AuditEventDTO(serviceName, action, status, details);
        kafkaTemplate.send(TOPIC, event);
    }
}

