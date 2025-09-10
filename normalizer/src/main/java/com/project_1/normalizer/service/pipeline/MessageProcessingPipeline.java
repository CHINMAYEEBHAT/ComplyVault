package com.project_1.normalizer.service.pipeline;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageProcessingPipeline {

    private final List<MessageProcessor> processors;

    public void processMessage(MessageProcessingContext context) {
        for (MessageProcessor processor : processors) {
            if (processor.canProcess(context)) {
                try {
                    processor.process(context);
                    log.debug("Processor {} completed for message {}",
                            processor.getClass().getSimpleName(),
                            context.getMessageId());
                } catch (Exception e) {
                    context.setLastError(e);
                    log.error("Processor {} failed for message {}: {}",
                            processor.getClass().getSimpleName(),
                            context.getMessageId(), e.getMessage());
                    throw e;
                }
            }
        }
        context.setProcessed(true);
    }
}
