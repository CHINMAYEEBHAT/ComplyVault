package com.smarsh.AuditService.service;

import com.smarsh.AuditService.dto.AuditEventDTO;
import com.smarsh.AuditService.model.AuditLog;
import com.smarsh.AuditService.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository repository;

    public void record(AuditEventDTO event) {
        AuditLog log = AuditLog.builder()
                .serviceName(event.getServiceName())
                .action(event.getAction())
                .status(event.getStatus())
                .details(event.getDetails())
                .timestamp(event.getTimestamp())
                .build();

        repository.save(log);
    }
}
