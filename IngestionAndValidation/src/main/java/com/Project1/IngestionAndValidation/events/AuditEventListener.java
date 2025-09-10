package com.Project1.IngestionAndValidation.events;

public interface AuditEventListener {
    void onEvent(AuditEvent event);
}