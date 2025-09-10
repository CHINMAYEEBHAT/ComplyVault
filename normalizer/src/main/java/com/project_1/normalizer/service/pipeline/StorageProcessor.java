package com.project_1.normalizer.service.pipeline;

import com.project_1.normalizer.service.StorageService;
import com.project_1.normalizer.service.audit.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class StorageProcessor implements MessageProcessor {

    private final List<StorageService> storageServices;
    private final AuditService auditService;

    @Override
    public boolean canProcess(MessageProcessingContext context) {
        return context.getCanonicalMessage() != null && !context.isProcessed();
    }

    @Override
    public void process(MessageProcessingContext context) {
        String messageId = context.getCanonicalMessage().getMessageId();

        try {
            storageServices.forEach(storage ->
                    storage.store(context.getCanonicalMessage(), context.getRawMessage()));

            auditService.logEvent("STORAGE", "SUCCESS",
                    "Message stored in all storage services", messageId);
            log.info("Message stored successfully: {}", messageId);
        } catch (Exception e) {
            auditService.logEvent("STORAGE", "FAILED",
                    "Storage failed: " + e.getMessage(), messageId);
            throw e;
        }
    }
}
