package com.smarsh.AuditService.consumer;

import com.project_1.normalizer.dto.AuditEventDTO; // 🔹 Import the correct class
import com.smarsh.AuditService.model.AuditLog;
import com.smarsh.AuditService.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditConsumer {

    private final AuditLogRepository repository;

    @KafkaListener(topics = "audit-topic", groupId = "audit-service")
    public void consumeAuditEvent(AuditEventDTO event) { // 🔹 Change parameter type
        log.info("Received audit event: {}", event);

        AuditLog logEntry = AuditLog.builder()
                .serviceName(event.getServiceName())
                .action(event.getAction())
                .status(event.getStatus())
                .details(event.getDetails())
                .timestamp(event.getTimestamp() != null ? event.getTimestamp() : Instant.now())
                .build();

        repository.save(logEntry);
    }
}