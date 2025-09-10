package com.project_1.normalizer.service.pipeline;

import com.project_1.normalizer.exception.DuplicateMessageException;
import com.project_1.normalizer.model.CanonicalMessage;
import com.project_1.normalizer.repository.UniqueIdRepository;
import com.project_1.normalizer.service.audit.AuditService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DuplicateCheckProcessorTest {

    @Mock
    private UniqueIdRepository uniqueIdRepository;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private DuplicateCheckProcessor processor;

    private MessageProcessingContext context;
    private CanonicalMessage message;

    @BeforeEach
    void setUp() {
        message = CanonicalMessage.builder()
                .messageId("test-123")
                .tenantId("tenant-001")
                .build();

        context = new MessageProcessingContext();
        context.setCanonicalMessage(message);
        context.setProcessed(false);
    }

    @Test
    void canProcess_ValidContext_ReturnsTrue() {
        assertTrue(processor.canProcess(context));
    }

    @Test
    void canProcess_NoMessage_ReturnsFalse() {
        context.setCanonicalMessage(null);
        assertFalse(processor.canProcess(context));
    }

    @Test
    void canProcess_AlreadyProcessed_ReturnsFalse() {
        context.setProcessed(true);
        assertFalse(processor.canProcess(context));
    }

    @Test
    void process_NoDuplicate_Success() {
        // Given
        when(uniqueIdRepository.existsById("test-123")).thenReturn(false);

        // When
        assertDoesNotThrow(() -> processor.process(context));

        // Then
        verify(auditService).logEvent("DUPLICATE_CHECK", "SUCCESS", "No duplicate found", "test-123");
    }

    @Test
    void process_DuplicateExists_ThrowsException() {
        // Given
        when(uniqueIdRepository.existsById("test-123")).thenReturn(true);

        // When & Then
        assertThrows(DuplicateMessageException.class, () -> processor.process(context));
        verify(auditService).logEvent("DUPLICATE_CHECK", "FAILED", "Duplicate message detected", "test-123");
    }
}
