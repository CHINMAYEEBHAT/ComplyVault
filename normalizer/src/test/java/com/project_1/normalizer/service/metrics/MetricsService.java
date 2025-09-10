package com.project_1.normalizer.service.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MetricsServiceTest {

    private MetricsService metricsService;
    private MeterRegistry meterRegistry;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        metricsService = new MetricsService(meterRegistry);
    }

    @Test
    void incrementCounter_NewCounter_CreatesAndIncrementsCounter() {
        // When
        metricsService.incrementCounter("test.counter");

        // Then
        Counter counter = meterRegistry.find("test.counter").counter();
        assertNotNull(counter);
        assertEquals(1.0, counter.count());
    }

    @Test
    void incrementCounter_WithTags_CreatesTaggedCounter() {
        // When
        metricsService.incrementCounter("test.counter", "tag1", "value1", "tag2", "value2");

        // Then
        Counter counter = meterRegistry.find("test.counter")
                .tag("tag1", "value1")
                .tag("tag2", "value2")
                .counter();
        assertNotNull(counter);
        assertEquals(1.0, counter.count());
    }

    @Test
    void getTimer_NewTimer_CreatesTimer() {
        // When
        Timer timer = metricsService.getTimer("test.timer");

        // Then
        assertNotNull(timer);
        assertEquals("test.timer", timer.getId().getName());
    }

    @Test
    void getTimer_ExistingTimer_ReturnsSameInstance() {
        // When
        Timer timer1 = metricsService.getTimer("test.timer");
        Timer timer2 = metricsService.getTimer("test.timer");

        // Then
        assertSame(timer1, timer2);
    }
}