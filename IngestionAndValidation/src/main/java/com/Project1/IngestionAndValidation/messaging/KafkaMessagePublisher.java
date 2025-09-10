package com.Project1.IngestionAndValidation.messaging;

import com.Project1.IngestionAndValidation.kafka.MessageProducer;
import org.springframework.stereotype.Service;

@Service
public class KafkaMessagePublisher implements MessagePublisher {
    private final MessageProducer messageProducer;

    public KafkaMessagePublisher(MessageProducer messageProducer) {
        this.messageProducer = messageProducer;
    }

    @Override
    public void publishToNormalizer(Object message) {
        messageProducer.sendToNormalizer(message);
    }

    @Override
    public void publishAudit(Object auditEvent) {
        messageProducer.sendAudit(auditEvent);
    }
}