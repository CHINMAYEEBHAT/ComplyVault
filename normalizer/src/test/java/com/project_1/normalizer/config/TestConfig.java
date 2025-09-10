package com.project_1.normalizer.config;

import com.project_1.normalizer.repository.ElasticMessageRepository;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.kafka.core.KafkaTemplate;

@TestConfiguration
public class TestConfig {

    @MockBean
    private ElasticMessageRepository elasticMessageRepository;

    @MockBean
    private KafkaTemplate<String, Object> kafkaTemplate;
}