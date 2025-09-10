package com.Project1.IngestionAndValidation.repository;

import com.Project1.IngestionAndValidation.Models.ProcessedMessage;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

public interface ProcessedMessageRepository extends MongoRepository<ProcessedMessage, String> {
    Optional<ProcessedMessage> findByStableId(String stableId);
    List<ProcessedMessage> findByTenantId(String tenantId);

    default boolean isDuplicate(String stableId) {
        return findByStableId(stableId).isPresent();
    }

    // ❌ Remove this:
    // void deleteByMessageId(String tenantId);

    // ✅ Not needed — deleteById(String id) already exists from MongoRepository
}
