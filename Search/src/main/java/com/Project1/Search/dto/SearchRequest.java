package com.Project1.Search.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.Instant;
import java.util.List;

@Data
@NotBlank(message = "tenantId is required")
public class SearchRequest {
    // General search
    private String keyword;
    private String tenantId;

    // Field-specific searches
    private String messageId;
    private String subject;
    private String body;
    private String network;
    private Boolean flagged;

    // Context searches
    private String team;
    private String channel;
    private String rawReference;

    // Participant searches
    private List<String> participantIds;
    private List<String> participantRoles;

    // Flag info searches
    private String flagDescription;
    private String ruleId;

    // Time range searches
    private CharSequence startTime;
    private CharSequence endTime;
    private Instant startFlagTime;
    private Instant endFlagTime;

    // Add these getter methods for parsing
    public CharSequence getStartTime() {
        return startTime;
    }

    public CharSequence getEndTime() {
        return endTime;
    }


    // Pagination
    private int page = 0;
    private int size = 20;

    // Search options
    private boolean exactMatch = false;
    private boolean partialMatch = true;
}
