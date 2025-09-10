package com.project_1.normalizer.service.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MetricsService {

    private final MeterRegistry meterRegistry;
    private final Map<String, Counter> counters = new ConcurrentHashMap<>();
    private final Map<String, Timer> timers = new ConcurrentHashMap<>();

    public void incrementCounter(String name, String... tags) {
        String key = buildKey(name, tags);
        counters.computeIfAbsent(key, k ->
                        Counter.builder(name)
                                .tags(tags)
                                .register(meterRegistry))
                .increment();
    }

    public Timer getTimer(String name) {
        return timers.computeIfAbsent(name, k ->
                Timer.builder(name).register(meterRegistry));
    }

    public Timer.Sample startTimer(String name) {
        Timer timer = getTimer(name);
        return Timer.start(meterRegistry);
    }

    public void recordTime(String name, long durationMs) {
        Timer timer = getTimer(name);
        timer.record(java.time.Duration.ofMillis(durationMs));
    }

    private String buildKey(String name, String... tags) {
        StringBuilder sb = new StringBuilder(name);
        for (String tag : tags) {
            sb.append(":").append(tag);
        }
        return sb.toString();
    }
}