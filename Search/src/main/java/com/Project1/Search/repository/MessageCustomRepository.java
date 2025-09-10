package com.Project1.Search.repository;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.QueryBuilders;
import com.Project1.Search.dto.SearchRequest;
import com.Project1.Search.model.Message;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Criteria;
import org.springframework.data.elasticsearch.core.query.CriteriaQuery;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@Repository
@RequiredArgsConstructor
public class MessageCustomRepository {
    private ElasticsearchClient elasticsearchClient;
    private final ElasticsearchOperations elasticsearchOperations;
    private static final Logger log = LoggerFactory.getLogger(MessageCustomRepository.class);

    public void debugElasticsearchData() {
        try {
            log.info("=== ELASTICSEARCH DEBUG ===");

            // Get first 10 documents to see the actual structure
            SearchHits<Message> allHits = elasticsearchOperations.search(
                    (Query) Query.findAll().setPageable(PageRequest.of(0, 10)),
                    Message.class
            );

            System.out.println("Total documents in ES: " + allHits.getTotalHits());

            for (SearchHit<Message> hit : allHits.getSearchHits()) {
                Message msg = hit.getContent();
                System.out.println("Message ID: " + msg.getMessageId());
                System.out.println("Tenant ID: '" + msg.getTenantId() + "'");
                System.out.println("Network: " + msg.getNetwork());
                System.out.println("Flagged: " + msg.isFlagged());
                System.out.println("---");
            }

            // Test exact tenant search
            SearchHits<Message> tenantHits = elasticsearchOperations.search(
                    new CriteriaQuery(new Criteria("tenantId").is("Canara Bank")),
                    Message.class
            );
            System.out.println("Messages for 'Canara Bank' with tenantId: " + tenantHits.getTotalHits());

            // Test with keyword
            SearchHits<Message> keywordHits = elasticsearchOperations.search(
                    new CriteriaQuery(new Criteria("tenantId.keyword").is("Canara Bank")),
                    Message.class
            );
            System.out.println("Messages for 'Canara Bank' with tenantId.keyword: " + keywordHits.getTotalHits());

        } catch (Exception e) {
            log.info("Debug error: " + e.getMessage());
            e.printStackTrace();
        }
    }


    public Page<Message> advancedSearch(SearchRequest request, Pageable pageable) {
        try {
            log.info("=== STARTING SEARCH ===");
            System.out.println("Request: " + request.toString());

            // Always start with tenantId
            // Case-insensitive tenant search
            Criteria criteria = new Criteria("tenantId").is(request.getTenantId());
            boolean hasOtherFilters = false;
            // KEYWORD SEARCH - Use matches() instead of contains()
            if (StringUtils.hasText(request.getKeyword())) {
                hasOtherFilters = true;
                System.out.println("Adding keyword: " + request.getKeyword());
                Criteria keywordCriteria = new Criteria();
                keywordCriteria.or(new Criteria("content.subject").matches(request.getKeyword()))
                        .or(new Criteria("content.body").matches(request.getKeyword()))
                        .or(new Criteria("participants.id").matches(request.getKeyword()))
                        .or(new Criteria("flagInfo.flagDescription").matches(request.getKeyword()))
                        .or(new Criteria("network").matches(request.getKeyword()));
                criteria.and(keywordCriteria);
            }

            // SUBJECT SEARCH - Use proper field names
            if (StringUtils.hasText(request.getSubject())) {
                hasOtherFilters = true;
                System.out.println("Adding subject: " + request.getSubject());
                if (request.isExactMatch()) {
                    criteria.and(new Criteria("content.subject.keyword").is(request.getSubject()));
                } else {
                    criteria.and(new Criteria("content.subject").matches(request.getSubject()));
                }
            }

            // BODY SEARCH
            if (StringUtils.hasText(request.getBody())) {
                hasOtherFilters = true;
                criteria.and(new Criteria("content.body").matches(request.getBody()));
            }

            // NETWORK FILTER
            if (StringUtils.hasText(request.getNetwork())) {
                hasOtherFilters = true;
                criteria.and(new Criteria("network.keyword").is(request.getNetwork()));
            }

            // FLAGGED FILTER
            if (request.getFlagged() != null) {
                hasOtherFilters = true;
                criteria.and(new Criteria("flagged").is(request.getFlagged()));
            }

            // PARTICIPANT IDs - Use proper field names and syntax
            if (request.getParticipantIds() != null && !request.getParticipantIds().isEmpty()) {
                hasOtherFilters = true;
                System.out.println("Adding participant IDs: " + request.getParticipantIds());
                Criteria participantCriteria = new Criteria("participants.id.keyword");
                participantCriteria.in(request.getParticipantIds().toArray());
                criteria.and(participantCriteria);
            }

            // PARTICIPANT ROLES
            if (request.getParticipantRoles() != null && !request.getParticipantRoles().isEmpty()) {
                hasOtherFilters = true;
                Criteria roleCriteria = new Criteria("participants.role.keyword");
                roleCriteria.in(request.getParticipantRoles().toArray());
                criteria.and(roleCriteria);
            }

            // FLAG DESCRIPTION
            if (StringUtils.hasText(request.getFlagDescription())) {
                hasOtherFilters = true;
                criteria.and(new Criteria("flagInfo.flagDescription").matches(request.getFlagDescription()));
            }

            // RULE ID
            if (StringUtils.hasText(request.getRuleId())) {
                hasOtherFilters = true;
                criteria.and(new Criteria("flagInfo.ruleId.keyword").is(request.getRuleId()));
            }

            // TIME RANGES - Your timestamps are Long in ES, not Instant
            if (request.getStartTime() != null && request.getEndTime() != null) {
                hasOtherFilters = true;
                Instant startInstant = Instant.parse(request.getStartTime());
                Instant endInstant = Instant.parse(request.getEndTime());
            }


            // MESSAGE ID SEARCH
            if (StringUtils.hasText(request.getMessageId())) {
                hasOtherFilters = true;
                criteria.and(new Criteria("messageId.keyword").is(request.getMessageId()));
            }
            // If only tenantId is present, just fetch all messages for that tenant
            if (!hasOtherFilters) {
                List<Message> allMessages = elasticsearchOperations.search((Query) new CriteriaQuery(new Criteria("tenantId").is(request.getTenantId())).setPageable(pageable), Message.class)
                        .getSearchHits().stream()
                        .map(hit -> hit.getContent())
                        .collect(Collectors.toList());

                long total = elasticsearchOperations.count(
                        new CriteriaQuery(new Criteria("tenantId").is(request.getTenantId())),
                        Message.class
                );

                return new PageImpl<>(allMessages, pageable, total);
            }
            CriteriaQuery query = new CriteriaQuery(criteria).setPageable(pageable);

            System.out.println("Final Criteria: " + criteria.toString());
            System.out.println("Executing query...");

            SearchHits<Message> searchHits = elasticsearchOperations.search(query, Message.class);

            log.info("Total hits found: " + searchHits.getTotalHits());

            List<Message> messages = searchHits.getSearchHits().stream()
                    .map(SearchHit::getContent)
                    .collect(Collectors.toList());

            System.out.println("Returning " + messages.size() + " messages");
            log.info("=== SEARCH COMPLETED ===");

            return new PageImpl<>(messages, pageable, searchHits.getTotalHits());

        } catch (Exception e) {
            log.info("ERROR in advancedSearch: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Search failed: " + e.getMessage(), e);
        }
    }

    // NEW METHOD: fetch unique tenant IDs - Simple approach that works
    public List<String> getUniqueTenantIds() {
        try {
            // Simple approach: get all messages and extract unique tenant IDs
            SearchHits<Message> searchHits = elasticsearchOperations.search(
                    Query.findAll(),
                    Message.class
            );

            return searchHits.getSearchHits().stream()
                    .map(SearchHit::getContent)
                    .map(Message::getTenantId) // Make sure this method exists in your Message class
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());

        } catch (Exception e) {
            System.err.println("Error fetching unique tenant IDs: " + e.getMessage());
            e.printStackTrace();
            return Collections.emptyList();
        }
    }
}