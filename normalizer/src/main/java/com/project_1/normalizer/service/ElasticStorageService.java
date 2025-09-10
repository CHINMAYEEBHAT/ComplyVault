package com.project_1.normalizer.service;

import com.project_1.normalizer.dto.AuditEventDTO;
import com.project_1.normalizer.kafka.ComplianceProducer;
import com.project_1.normalizer.model.CanonicalMessage;
import com.project_1.normalizer.repository.ElasticMessageRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Slf4j
@Service
public class ElasticStorageService implements StorageService {

    private final ElasticMessageRepository elasticRepo;
    private final ComplianceProducer complianceProducer;

    public ElasticStorageService(ElasticMessageRepository elasticRepo,
                                 ComplianceProducer complianceProducer) {
        this.elasticRepo = elasticRepo;
        this.complianceProducer = complianceProducer;
    }

    @Override
    public void store(CanonicalMessage message, String raw) {
        try {
            message.setCreatedAt(Instant.now());
            // Optionally set ID to null to let ES generate it
            if (message.getMessageId() == null || message.getMessageId().isEmpty()) {
                message.setMessageId(null);
            }
            elasticRepo.save(message);
            log.info("✅ Message indexed in Elasticsearch successfully {}", message.getMessageId());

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
            log.error("❌ Elasticsearch save failed for {}: {}", message.getMessageId(), e.getMessage());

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
        }
    }
}
