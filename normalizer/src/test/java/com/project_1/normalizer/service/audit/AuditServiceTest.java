package com.project_1.normalizer.service.audit;

import com.project_1.normalizer.dto.AuditEventDTO;
import com.project_1.normalizer.kafka.ComplianceProducer;
import com.project_1.normalizer.service.metrics.MetricsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuditServiceTest {

    @Mock
    private ComplianceProducer complianceProducer;

    @Mock
    private MetricsService metricsService;

    @InjectMocks
    private AuditService auditService;

    @Test
    void logEvent_Success_SendsAuditEvent() {
        // When
        auditService.logEvent("TEST_ACTION", "SUCCESS", "Test details", "msg-123");

        // Then
        verify(complianceProducer).sendAuditEvent(any(AuditEventDTO.class));
        verify(metricsService).incrementCounter("audit.events.sent", "action", "TEST_ACTION", "status", "SUCCESS");
    }

    @Test
    void logEvent_ProducerFails_LogsError() {
        // Given
        doThrow(new RuntimeException("Kafka error")).when(complianceProducer).sendAuditEvent(any());

        // When
        auditService.logEvent("TEST_ACTION", "SUCCESS", "Test details", "msg-123");

        // Then
        verify(metricsService).incrementCounter("audit.events.failed");
    }
}
