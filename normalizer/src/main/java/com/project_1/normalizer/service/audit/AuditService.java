package com.project_1.normalizer.service.audit;

import com.project_1.normalizer.dto.AuditEventDTO;
import com.project_1.normalizer.kafka.ComplianceProducer;
import com.project_1.normalizer.service.metrics.MetricsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    private final ComplianceProducer complianceProducer;
    private final MetricsService metricsService;
    private static final String SERVICE_NAME = "NormalizerApp";

    public void logEvent(String action, String status, String details, String messageId) {
        try {
            AuditEventDTO event = new AuditEventDTO(
                    SERVICE_NAME,
                    action,
                    status,
                    details,
                    Instant.now(),
                    messageId
            );

            complianceProducer.sendAuditEvent(event);
            metricsService.incrementCounter("audit.events.sent", "action", action, "status", status);

            log.debug("Audit event logged: action={}, status={}, messageId={}",
                    action, status, messageId);
        } catch (Exception e) {
            log.error("Failed to log audit event: action={}, messageId={}, error={}",
                    action, messageId, e.getMessage());
            metricsService.incrementCounter("audit.events.failed");
        }
    }
}