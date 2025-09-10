package com.Project1.IngestionAndValidation.events;

import com.Project1.IngestionAndValidation.dto.AuditEventDTO;
import com.Project1.IngestionAndValidation.kafka.MessageProducer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class KafkaAuditEventListener implements AuditEventListener {
    private final MessageProducer messageProducer;

    public KafkaAuditEventListener(MessageProducer messageProducer) {
        this.messageProducer = messageProducer;
    }

    @Override
    public void onEvent(AuditEvent event) {
        try {
            AuditEventDTO dto = new AuditEventDTO(
                    event.getServiceName(),
                    event.getAction(),
                    event.getStatus(),
                    event.getDetails(),
                    event.getTimestamp()
            );

            messageProducer.sendAudit(dto);
        } catch (Exception e) {
            log.error("Failed to send audit event", e);
        }
    }
}