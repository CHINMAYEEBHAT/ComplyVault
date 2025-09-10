package com.project_1.normalizer.health;

import com.project_1.normalizer.repository.ElasticMessageRepository;
import com.project_1.normalizer.repository.UniqueIdRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
//import org.springframework.boot.actuator.health.Health;
//import org.springframework.boot.actuator.health.HealthIndicator;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NormalizerHealthIndicator implements HealthIndicator {

    private final ElasticMessageRepository elasticRepository;
    private final UniqueIdRepository uniqueIdRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;  // <-- FIXED

    @Override
    public Health health() {
        try {
            // Check Elasticsearch
            long elasticCount = elasticRepository.count();

            // Check MongoDB
            long mongoCount = uniqueIdRepository.count();

            // Check Kafka (create/close a producer)
            kafkaTemplate.getProducerFactory().createProducer().close();

            return Health.up()
                    .withDetail("elasticsearch", "Available - " + elasticCount + " documents")
                    .withDetail("mongodb", "Available - " + mongoCount + " unique IDs")
                    .withDetail("kafka", "Available")
                    .build();
        } catch (Exception e) {
            log.error("Health check failed", e);
            return Health.down()
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}
