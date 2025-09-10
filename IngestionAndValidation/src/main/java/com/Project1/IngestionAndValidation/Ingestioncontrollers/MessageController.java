package com.Project1.IngestionAndValidation.Ingestioncontrollers;

import com.Project1.IngestionAndValidation.dto.response.ErrorDetail;
import com.Project1.IngestionAndValidation.dto.response.MessageResponse;
import com.Project1.IngestionAndValidation.exceptions.DuplicateMessageException;
import com.Project1.IngestionAndValidation.services.MessageProcessingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

//import javax.validation.Valid;
//import javax.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.UUID;

//@RestController
//@RequestMapping("/api/messages")
//@RequiredArgsConstructor
//@Validated
//@Slf4j
//public class MessageController {
//
//    private final MessageProcessingService messageProcessingService;
//
//    @PostMapping
//    @ResponseStatus(HttpStatus.ACCEPTED)
//    public ResponseEntity<MessageResponse> ingestMessage(
//            @RequestBody String payload) {
//
//        String correlationId = UUID.randomUUID().toString();
//        MDC.put("correlationId", correlationId);
//
//        try {
//            log.info("Processing message ingestion request with correlationId: {}", correlationId);
//
//            String stableId = messageProcessingService.processPayload(payload);
//
//            MessageResponse response = MessageResponse.builder()
//                    .status("SUCCESS")
//                    .message("Message processed successfully")
//                    .stableId(stableId)
//                    .correlationId(correlationId)
//                    .timestamp(Instant.now())
//                    .build();
//
//            // Return a 202 ACCEPTED status, consistent with the annotation.
//            return ResponseEntity.accepted().body(response);
//
//        } catch (DuplicateMessageException e) {
//            log.warn("DUPLICATE: {}", e.getMessage());
//            MessageResponse response = MessageResponse.builder()
//                    .status("ERROR")
//                    .message("Duplicate message: " + e.getMessage())
//                    .error(ErrorDetail.builder()
//                            .code("DUPLICATE_MESSAGE")
//                            .message("The message provided has already been processed.")
//                            .build())
//                    .correlationId(correlationId)
//                    .timestamp(Instant.now())
//                    .build();
//            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
//
//        } catch (Exception e) {
//            log.error("Error during message ingestion with correlationId: {}", correlationId, e);
//            // Calling the new method to handle the error response
//            return handleInternalError(e, correlationId);
//        } finally {
//            MDC.remove("correlationId");
//        }
//    }
//
//    /**
//     * This method handles internal server errors and creates a standardized error response.
//     * It has been moved outside the ingestMessage method to correct the syntax error.
//     * @param e The exception that was caught.
//     * @param correlationId The correlation ID for the request.
//     * @return A ResponseEntity with an internal server error status and a descriptive body.
//     */
//    private ResponseEntity<MessageResponse> handleInternalError(Exception e, String correlationId) {
//        MessageResponse response = MessageResponse.builder()
//                .status("ERROR")
//                .message("Internal server error")
//                .error(ErrorDetail.builder()
//                        .code("INTERNAL_ERROR")
//                        .message("An unexpected error occurred: " + e.getMessage())
//                        .build())
//                .correlationId(correlationId)
//                .timestamp(Instant.now())
//                .build();
//
//        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
//    }
//}
@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
@Validated
@Slf4j
public class MessageController {

    private final MessageProcessingService messageProcessingService;

    @PostMapping("/email")
    public ResponseEntity<MessageResponse> ingestEmail(@RequestBody String payload) {
        return ingestMessage(payload, "email");
    }

    @PostMapping("/slack")
    public ResponseEntity<MessageResponse> ingestSlack(@RequestBody String payload) {
        return ingestMessage(payload, "slack");
    }

    private ResponseEntity<MessageResponse> ingestMessage(String payload, String network) {
        String correlationId = UUID.randomUUID().toString();
        MDC.put("correlationId", correlationId);

        try {
            log.info("Processing {} message ingestion request, correlationId={}", network, correlationId);

            String stableId = messageProcessingService.processPayload(payload, network);

            MessageResponse response = MessageResponse.builder()
                    .status("SUCCESS")
                    .message(network + " message processed successfully")
                    .stableId(stableId)
                    .correlationId(correlationId)
                    .timestamp(Instant.now())
                    .build();

            return ResponseEntity.accepted().body(response);

        } catch (DuplicateMessageException e) {
            log.warn("DUPLICATE {} MESSAGE: {}", network, e.getMessage());
            MessageResponse response = MessageResponse.builder()
                    .status("ERROR")
                    .message("Duplicate " + network + " message: " + e.getMessage())
                    .error(ErrorDetail.builder()
                            .code("DUPLICATE_MESSAGE")
                            .message("The message has already been processed.")
                            .build())
                    .correlationId(correlationId)
                    .timestamp(Instant.now())
                    .build();
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);

        } catch (Exception e) {
            log.error("Error during {} message ingestion with correlationId: {}", network, correlationId, e);
            return handleInternalError(e, correlationId, network);
        } finally {
            MDC.remove("correlationId");
        }
    }

    private ResponseEntity<MessageResponse> handleInternalError(Exception e, String correlationId, String network) {
        MessageResponse response = MessageResponse.builder()
                .status("ERROR")
                .message("Internal server error while processing " + network + " message")
                .error(ErrorDetail.builder()
                        .code("INTERNAL_ERROR")
                        .message("An unexpected error occurred: " + e.getMessage())
                        .build())
                .correlationId(correlationId)
                .timestamp(Instant.now())
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
