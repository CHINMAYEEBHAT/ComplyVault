package com.project_1.normalizer.service;

import com.project_1.normalizer.dto.AuditEventDTO;
import com.project_1.normalizer.exception.StorageException;
import com.project_1.normalizer.kafka.ComplianceProducer;
import com.project_1.normalizer.model.CanonicalMessage;
import com.project_1.normalizer.repository.ElasticMessageRepository;
import com.project_1.normalizer.service.resilience.CircuitBreaker;
import com.project_1.normalizer.service.resilience.RetryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResilientElasticStorageService implements StorageService {

    private final ElasticMessageRepository elasticRepo;
    private final ComplianceProducer complianceProducer;
    private final CircuitBreaker circuitBreaker;
    private final RetryService retryService;

    @Override
    public void store(CanonicalMessage message, String raw) {
        try {
            circuitBreaker.execute("elasticsearch-storage", () -> {
                try {
                    return retryService.executeWithRetry("elasticsearch-save", () -> {
                        message.setCreatedAt(Instant.now());
                        return elasticRepo.save(message);
                    });
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });

            log.info("Message indexed in Elasticsearch successfully: {}", message.getMessageId());

            // Audit success
            complianceProducer.sendAuditEvent(
                    new AuditEventDTO(
                            "NormalizerApp",
                            "STORED_ELASTIC",
                            "SUCCESS",
                            "Indexed into Elasticsearch with ID " + message.getMessageId(),
                            Instant.now(),
                            message.getMessageId()
                    )
            );

        } catch (Exception e) {
            log.error("Elasticsearch save failed for {}: {}", message.getMessageId(), e.getMessage());

            // Audit failure
            complianceProducer.sendAuditEvent(
                    new AuditEventDTO(
                            "NormalizerApp",
                            "STORE_ELASTIC_FAILED",
                            "FAILED",
                            "Error: " + e.getMessage(),
                            Instant.now(),
                            message.getMessageId()
                    )
            );

            throw new StorageException("Failed to store message in Elasticsearch", e);
        }
    }
}