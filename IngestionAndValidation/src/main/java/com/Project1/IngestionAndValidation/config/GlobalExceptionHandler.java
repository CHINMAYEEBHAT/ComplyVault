package com.Project1.IngestionAndValidation.config;

import com.Project1.IngestionAndValidation.dto.response.ErrorDetail;
import com.Project1.IngestionAndValidation.dto.response.MessageResponse;
import com.Project1.IngestionAndValidation.exceptions.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.Instant;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(DuplicateMessageException.class)
    public ResponseEntity<MessageResponse> handleDuplicateMessage(DuplicateMessageException e) {
        log.warn("Duplicate message: {}", e.getMessage());

        MessageResponse response = MessageResponse.builder()
                .status("DUPLICATE")
                .message(e.getMessage())
                .error(ErrorDetail.builder()
                        .code(e.getErrorCode())
                        .message(e.getMessage())
                        .context(e.getContext())
                        .build())
                .timestamp(Instant.now())
                .build();

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<MessageResponse> handleValidation(ValidationException e) {
        log.error("Validation error: {}", e.getMessage());

        MessageResponse response = MessageResponse.builder()
                .status("VALIDATION_FAILED")
                .message(e.getMessage())
                .error(ErrorDetail.builder()
                        .code(e.getErrorCode())
                        .message(e.getMessage())
                        .context(e.getContext())
                        .build())
                .timestamp(Instant.now())
                .build();

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(StorageException.class)
    public ResponseEntity<MessageResponse> handleStorage(StorageException e) {
        log.error("Storage error: {}", e.getMessage(), e);

        MessageResponse response = MessageResponse.builder()
                .status("STORAGE_ERROR")
                .message("Failed to store message")
                .error(ErrorDetail.builder()
                        .code(e.getErrorCode())
                        .message(e.getMessage())
                        .build())
                .timestamp(Instant.now())
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<MessageResponse> handleGeneral(Exception e) {
        log.error("Unexpected error", e);

        MessageResponse response = MessageResponse.builder()
                .status("ERROR")
                .message("An unexpected error occurred")
                .error(ErrorDetail.builder()
                        .code("INTERNAL_ERROR")
                        .message(e.getMessage())
                        .build())
                .timestamp(Instant.now())
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}