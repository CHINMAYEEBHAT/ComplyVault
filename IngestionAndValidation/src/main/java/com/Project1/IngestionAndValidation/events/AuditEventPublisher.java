package com.Project1.IngestionAndValidation.events;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@Slf4j
public class AuditEventPublisher {
    private final List<AuditEventListener> listeners;

    public AuditEventPublisher(List<AuditEventListener> listeners) {
        this.listeners = listeners;
    }

    public void publishEvent(AuditEvent event) {
        listeners.forEach(listener -> {
            try {
                listener.onEvent(event);
            } catch (Exception e) {
                log.error("Audit listener failed", e);
            }
        });
    }
}