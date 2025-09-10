package com.Project1.Search.service;

import com.Project1.Search.dto.SearchRequest;
import com.Project1.Search.model.Message;
import com.Project1.Search.repository.MessageCustomRepository;
import com.Project1.Search.repository.MessageRepository;
import com.Project1.Search.exception.SearchOperationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

// -------------------- STRATEGY INTERFACE --------------------
interface SearchStrategy {
    Page<Message> search(SearchRequest request, Pageable pageable);
}

// -------------------- STRATEGY IMPLEMENTATIONS --------------------
@RequiredArgsConstructor
@Slf4j
class KeywordSearchStrategy implements SearchStrategy {
    private final MessageRepository messageRepository;

    @Override
    public Page<Message> search(SearchRequest request, Pageable pageable) {
        log.info("KeywordSearchStrategy: tenant={}, keyword={}", request.getTenantId(), request.getKeyword());
        return messageRepository.fullTextSearch(request.getKeyword(), request.getTenantId(), pageable);
    }
}

@RequiredArgsConstructor
@Slf4j
class AdvancedSearchStrategy implements SearchStrategy {
    private final MessageCustomRepository messageCustomRepository;

    @Override
    public Page<Message> search(SearchRequest request, Pageable pageable) {
        log.info("AdvancedSearchStrategy: tenant={}", request.getTenantId());
        return messageCustomRepository.advancedSearch(request, pageable);
    }
}

// -------------------- FACTORY --------------------
@RequiredArgsConstructor
class SearchStrategyFactory {
    private final MessageRepository messageRepository;
    private final MessageCustomRepository messageCustomRepository;

    public SearchStrategy getStrategy(SearchRequest request) {
        if (request.getKeyword() != null && !request.getKeyword().trim().isEmpty()) {
            return new KeywordSearchStrategy(messageRepository);
        }
        return new AdvancedSearchStrategy(messageCustomRepository);
    }
}

// -------------------- SERVICE IMPLEMENTATION --------------------
@Service
@RequiredArgsConstructor
@Slf4j
public class MessageSearchServiceImpl implements MessageSearchService {

    private final MessageRepository messageRepository;
    private final MessageCustomRepository messageCustomRepository;

    @Override
    public Page<Message> searchMessages(SearchRequest request) {
        try {
            log.info("Performing search with request: {}", request);

            // Validate tenantId
            if (request.getTenantId() == null || request.getTenantId().trim().isEmpty()) {
                throw new IllegalArgumentException("Tenant ID is required for proper data isolation");
            }

            Pageable pageable = PageRequest.of(
                    request.getPage(),
                    request.getSize(),
                    Sort.by(Sort.Direction.DESC, "timestamp")
            );

            // Use Strategy + Factory
            SearchStrategyFactory factory = new SearchStrategyFactory(messageRepository, messageCustomRepository);
            SearchStrategy strategy = factory.getStrategy(request);
            Page<Message> results = strategy.search(request, pageable);

            log.info("Search returned {} results for tenant {}", results.getTotalElements(), request.getTenantId());
            return results;

        } catch (Exception e) {
            log.error("Error during search operation", e);
            throw new SearchOperationException("Search operation failed: " + e.getMessage(), e);
        }
    }

    @Override
    public Page<Message> fullTextSearch(String keyword, String tenantId, int page, int size) {
        try {
            log.info("Full text search - tenant: {}, keyword: {}", tenantId, keyword);
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp"));
            Page<Message> results = messageRepository.fullTextSearch(keyword, tenantId, pageable);
            log.info("Full text search found {} results", results.getTotalElements());
            return results;
        } catch (Exception e) {
            log.error("Error in full text search", e);
            throw new SearchOperationException("Full text search failed: " + e.getMessage(), e);
        }
    }

    @Override
    public Page<Message> searchByField(String field, String value, String tenantId, boolean exactMatch, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp"));
        if (exactMatch) {
            return messageRepository.exactMatchSearch(field, value, tenantId, pageable);
        } else {
            return messageRepository.partialMatchSearch(field, value, tenantId, pageable);
        }
    }

    @Override
    public Page<Message> searchByTimeRange(String tenantId, Instant start, Instant end, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp"));
        return messageRepository.findByTenantIdAndTimestampBetween(tenantId, start, end, pageable);
    }

    @Override
    public Page<Message> findByNetwork(String tenantId, String network, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp"));
        return messageRepository.findByTenantIdAndNetwork(tenantId, network, pageable);
    }

    @Override
    public Page<Message> findByFlaggedStatus(String tenantId, boolean flagged, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp"));
        return messageRepository.findByTenantIdAndFlagged(tenantId, flagged, pageable);
    }

    @Override
    public Page<Message> findByTeam(String tenantId, String team, int page, int size) {
        log.info("Find by team - tenant: {}, team: {}", tenantId, team);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp"));
        return messageRepository.findByTeam(team, tenantId, pageable);
    }

    @Override
    public Page<Message> findByChannel(String tenantId, String channel, int page, int size) {
        log.info("Find by channel - tenant: {}, channel: {}", tenantId, channel);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp"));
        return messageRepository.findByChannel(channel, tenantId, pageable);
    }

    @Override
    public Page<Message> findByParticipantId(String tenantId, String participantId, int page, int size) {
        log.info("Find by participantId - tenant: {}, participantId: {}", tenantId, participantId);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp"));
        return messageRepository.findByParticipantId(participantId, tenantId, pageable);
    }

    @Override
    public Page<Message> findByParticipantRole(String tenantId, String role, int page, int size) {
        log.info("Find by participantRole - tenant: {}, role: {}", tenantId, role);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp"));
        return messageRepository.findByParticipantRole(role, tenantId, pageable);
    }

    @Override
    public Page<Message> findByFlagDescription(String tenantId, String flagDescription, int page, int size) {
        log.info("Find by flagDescription - tenant: {}, flagDescription: {}", tenantId, flagDescription);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp"));
        return messageRepository.findByFlagDescription(flagDescription, tenantId, pageable);
    }

    @Override
    public Page<Message> findByRuleId(String tenantId, String ruleId, int page, int size) {
        log.info("Find by ruleId - tenant: {}, ruleId: {}", tenantId, ruleId);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp"));
        return messageRepository.findByRuleId(ruleId, tenantId, pageable);
    }

    @Override
    public Page<Message> searchByFlagTimeRange(String tenantId, Instant start, Instant end, int page, int size) {
        try {
            log.info("Search flagged messages by time range - tenant: {}, start: {}, end: {}", tenantId, start, end);
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "flagInfo.timestamp"));
            Page<Message> results = messageRepository.findByTenantIdAndFlagInfoTimestampBetween(
                    tenantId,
                    Optional.ofNullable(start).orElse(Instant.EPOCH),
                    Optional.ofNullable(end).orElse(Instant.now()),
                    pageable
            );
            log.info("Flag time range search returned {} results for tenant {}", results.getTotalElements(), tenantId);
            return results;
        } catch (IllegalArgumentException e) {
            log.warn("Invalid flag time range search request: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Error in searchByFlagTimeRange", e);
            throw new SearchOperationException("Search by flagged time range failed", e);
        }
    }

    // 🔹 NEW METHOD: Fetch unique tenant IDs
    public List<String> getTenants() {
        log.info("Fetching unique tenant IDs from messages");
        List<String> tenants = messageCustomRepository.getUniqueTenantIds();
        log.info("Found {} tenants", tenants.size());
        return tenants;
    }
}
