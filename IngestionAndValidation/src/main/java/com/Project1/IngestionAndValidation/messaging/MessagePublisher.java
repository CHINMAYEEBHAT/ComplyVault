package com.Project1.IngestionAndValidation.messaging;

public interface MessagePublisher {
    void publishToNormalizer(Object message);
    void publishAudit(Object auditEvent);
}