package com.project_1.normalizer.service.pipeline;

import com.project_1.normalizer.exception.DuplicateMessageException;
import com.project_1.normalizer.repository.UniqueIdRepository;
import com.project_1.normalizer.service.audit.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DuplicateCheckProcessor implements MessageProcessor {

    private final UniqueIdRepository uniqueIdRepository;
    private final AuditService auditService;

    @Override
    public boolean canProcess(MessageProcessingContext context) {
        return context.getCanonicalMessage() != null && !context.isProcessed();
    }

    @Override
    public void process(MessageProcessingContext context) {
        String messageId = context.getCanonicalMessage().getMessageId();

        if (uniqueIdRepository.existsById(messageId)) {
            auditService.logEvent("DUPLICATE_CHECK", "FAILED",
                    "Duplicate message detected", messageId);
            throw new DuplicateMessageException(messageId);
        }

        auditService.logEvent("DUPLICATE_CHECK", "SUCCESS",
                "No duplicate found", messageId);
        log.debug("Duplicate check passed for message: {}", messageId);
    }
}