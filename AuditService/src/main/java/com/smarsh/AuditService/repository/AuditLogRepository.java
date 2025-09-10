package com.smarsh.AuditService.repository;

import com.smarsh.AuditService.model.AuditLog;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AuditLogRepository extends MongoRepository<AuditLog, String> {
}

