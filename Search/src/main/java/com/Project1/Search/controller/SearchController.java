package com.Project1.Search.controller;

import com.Project1.Search.dto.SearchRequest;
import com.Project1.Search.model.Message;
import com.Project1.Search.repository.MessageCustomRepository;
import com.Project1.Search.repository.MessageRepository;
import com.Project1.Search.service.MessageSearchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@CrossOrigin(origins = "http://localhost:4200") // allow Angular calls from anywhere (use restrict in prod if needed)
@RestController
@RequestMapping("/api/messages") // matches Angular service paths
@RequiredArgsConstructor
@Slf4j
public class SearchController {

    private final MessageSearchService searchService;
    private final MessageRepository messageRepository;
    private final MessageCustomRepository messageCustomRepository;

    @GetMapping("/debug")
    public ResponseEntity<String> debugElasticsearch() {
        messageCustomRepository.debugElasticsearchData(); // Add this method to your repository
        return ResponseEntity.ok("Check console logs for debug info");
    }

    /**
     * Health check endpoint for search service
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", Instant.now());

        try {
            long messageCount = messageRepository.count();
            health.put("elasticsearch", Map.of("status", "UP", "messageCount", messageCount));
        } catch (Exception e) {
            health.put("elasticsearch", Map.of("status", "DOWN", "error", e.getMessage()));
        }

        return ResponseEntity.ok(health);
    }

    @GetMapping("/tenants")
    public ResponseEntity<List<String>> getTenants() {
        List<String> tenants = searchService.getTenants();
        return ResponseEntity.ok(tenants);
    }

    /**
     * Fetch unique tenant IDs for dropdown
     */
    @GetMapping("/tenants/unique")
    public ResponseEntity<List<String>> getUniqueTenantIds() {
        try {
            log.info("Fetching unique tenant IDs from Elasticsearch");

            List<String> sortedTenantIds = StreamSupport
                    .stream(messageRepository.findAll().spliterator(), false)
                    .map(Message::getTenantId)
                    .filter(Objects::nonNull)
                    .filter(id -> !id.trim().isEmpty())
                    .distinct()
                    .sorted()
                    .collect(Collectors.toList());

            log.info("Found {} unique tenant IDs", sortedTenantIds.size());
            return ResponseEntity.ok(sortedTenantIds);
        } catch (Exception e) {
            log.error("Error fetching tenant IDs", e);
            return ResponseEntity.status(500).body(new ArrayList<>());
        }
    }

    /**
     * Advanced search endpoint
     */
    @PostMapping("/search")
    public ResponseEntity<Page<Message>> search(@Valid @RequestBody SearchRequest request) {
        try {
            log.info("Received search request: {}", request);

            if (request.getTenantId() == null || request.getTenantId().trim().isEmpty()) {
                log.warn("Search request missing tenant ID");
                return ResponseEntity.badRequest().build();
            }

            Page<Message> results = searchService.searchMessages(request);
            log.info("Search completed successfully with {} results for tenant: {}",
                    results.getTotalElements(), request.getTenantId());
            return ResponseEntity.ok(results);
        } catch (IllegalArgumentException e) {
            log.warn("Invalid search request: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("Error performing search", e);
            return ResponseEntity.status(500).build();
        }
    }

    /**
     * Full text keyword search
     */
    @GetMapping("/keyword/{tenantId}")
    public ResponseEntity<Page<Message>> fullTextSearch(
            @PathVariable String tenantId,
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            if (tenantId == null || tenantId.trim().isEmpty()) {
                log.warn("Tenant ID is empty for keyword search");
                return ResponseEntity.badRequest().build();
            }

            if (keyword == null || keyword.trim().isEmpty()) {
                log.warn("Keyword is empty for search");
                return ResponseEntity.badRequest().build();
            }

            log.info("Keyword search - tenant: {}, keyword: {}, page: {}, size: {}",
                    tenantId, keyword, page, size);
            Page<Message> results = searchService.fullTextSearch(keyword, tenantId, page, size);
            log.info("Keyword search found {} results", results.getTotalElements());
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            log.error("Error in keyword search", e);
            return ResponseEntity.status(500).build();
        }
    }

    /**
     * Search by network
     */
    @GetMapping("/network/{tenantId}/{network}")
    public ResponseEntity<Page<Message>> findByNetwork(
            @PathVariable String tenantId,
            @PathVariable String network,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            log.info("Network search - tenant: {}, network: {}", tenantId, network);
            Page<Message> results = searchService.findByNetwork(tenantId, network, page, size);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            log.error("Error in network search", e);
            return ResponseEntity.status(500).build();
        }
    }

    /**
     * Search by flagged status
     */
    @GetMapping("/flagged/{tenantId}/{flagged}")
    public ResponseEntity<Page<Message>> findByFlaggedStatus(
            @PathVariable String tenantId,
            @PathVariable boolean flagged,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            log.info("Flagged status search - tenant: {}, flagged: {}", tenantId, flagged);
            Page<Message> results = searchService.findByFlaggedStatus(tenantId, flagged, page, size);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            log.error("Error in flagged status search", e);
            return ResponseEntity.status(500).build();
        }
    }
}




