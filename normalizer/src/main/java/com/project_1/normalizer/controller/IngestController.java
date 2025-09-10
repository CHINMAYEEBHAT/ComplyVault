package com.project_1.normalizer.controller;

import com.project_1.normalizer.model.CanonicalMessage;
import com.project_1.normalizer.service.MessageService;
import com.project_1.normalizer.service.metrics.MetricsService;
import io.micrometer.core.instrument.Timer;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@Slf4j
@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
@Validated
public class IngestController {

    private final MessageService messageService;
    private final MetricsService metricsService;

    //    @PostMapping("/ingest")
//    public ResponseEntity<CanonicalMessage> ingestMessage(
//            @RequestBody @NotBlank String payload) {
    @PostMapping("/ingest/slack")
    public ResponseEntity<CanonicalMessage> ingestSlack(@RequestBody @NotBlank String payload) throws IOException {
        return ingestMessage(payload, "slack");
    }

    @PostMapping("/ingest/email")
    public ResponseEntity<CanonicalMessage> ingestEmail(@RequestBody @NotBlank String payload) throws IOException {
        return ingestMessage(payload, "email");
    }

    private ResponseEntity<CanonicalMessage> ingestMessage(String payload, String network) throws IOException {
        Timer timer = metricsService.getTimer("http.requests");
        Timer.Sample sample = Timer.start();

        try {
            CanonicalMessage message = messageService.processMessage(payload);
            metricsService.incrementCounter("http.requests.success");
            return ResponseEntity.ok(message);
        } catch (IOException e) {
            log.error("Failed to normalize payload: {}", e.getMessage());
            metricsService.incrementCounter("http.requests.failed", "error", "IOException");
            throw new IllegalArgumentException("Invalid payload format", e);
        } finally {
            sample.stop(timer);
        }
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Normalizer service is running");
    }
}
