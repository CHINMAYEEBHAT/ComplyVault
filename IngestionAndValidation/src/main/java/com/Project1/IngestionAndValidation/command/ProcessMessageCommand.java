package com.Project1.IngestionAndValidation.command;

import com.Project1.IngestionAndValidation.services.MessageProcessingService;

public class ProcessMessageCommand implements Command {
    private final String rawPayload;
    private final String network;
    private final MessageProcessingService processingService;
    private String stableId;
    private boolean executed = false;

    public ProcessMessageCommand(String rawPayload,String network, MessageProcessingService processingService) {
        this.rawPayload = rawPayload;
        this.network= network;
        this.processingService = processingService;
    }

    @Override
    public void execute() {
        if (!executed) {
            stableId = processingService.processPayload(rawPayload,network);
            executed = true;
        }
    }

    @Override
    public void undo() {
        if (executed && stableId != null) {
            processingService.rollbackProcessing(stableId);
            executed = false;
        }
    }

    public String getStableId() {
        return stableId;
    }
}