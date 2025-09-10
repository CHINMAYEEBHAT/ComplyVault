package com.Project1.Search.consumer;

import com.Project1.Search.model.Message;
import com.Project1.Search.repository.MessageRepository;
import com.Project1.Search.service.MessageService;
import com.Project1.Search.service.mapper.MessageMapper;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class MessageConsumer {

    private final MessageRepository messageRepository;
    private final MessageMapper messageMapper;
    private final MeterRegistry meterRegistry;

    @KafkaListener(topics = "search-topic", groupId = "search-service")
    public void consume(String messageJson) {
        meterRegistry.counter("kafka.messages.consumed", "topic", "search-topic").increment();
        try {
            log.debug("Kafka payload: {}", messageJson);
            Message message = messageMapper.fromJson(messageJson);

            if (message.getMessageId() == null || message.getTenantId() == null) {
                log.warn("Dropping message missing required fields: {}", messageJson);
                meterRegistry.counter("kafka.messages.dropped", "reason", "missing_fields").increment();
                return;
            }

            messageRepository.save(message);
            meterRegistry.counter("kafka.messages.processed", "topic", "search-topic").increment();
        } catch (Exception e) {
            log.error("Failed to process Kafka message: {}", e.getMessage(), e);
            meterRegistry.counter("kafka.messages.failed", "topic", "search-topic", "exception", e.getClass().getSimpleName()).increment();
            // Optionally rethrow to let Kafka seek/retry / dead-letter behavior occur depending on config
            // throw new RuntimeException(e);
        }
    }
}
