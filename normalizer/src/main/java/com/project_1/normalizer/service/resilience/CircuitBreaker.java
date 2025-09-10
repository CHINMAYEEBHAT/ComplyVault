package com.project_1.normalizer.service.resilience;

import com.project_1.normalizer.exception.StorageException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Component
public class CircuitBreaker {

    private static final int FAILURE_THRESHOLD = 5;
    private static final long TIMEOUT_DURATION = 60000; // 1 minute

    private final AtomicInteger failureCount = new AtomicInteger(0);
    private final AtomicLong lastFailureTime = new AtomicLong(0);
    private volatile State state = State.CLOSED;

    public enum State {
        CLOSED, OPEN, HALF_OPEN
    }

    public <T> T execute(String operation, java.util.function.Supplier<T> supplier) throws Exception {
        if (state == State.OPEN) {
            if (System.currentTimeMillis() - lastFailureTime.get() > TIMEOUT_DURATION) {
                state = State.HALF_OPEN;
                log.info("Circuit breaker for {} is now HALF_OPEN", operation);
            } else {
                throw new StorageException("Circuit breaker is OPEN for " + operation, null);
            }
        }

        try {
            T result = supplier.get();
            onSuccess(operation);
            return result;
        } catch (Exception e) {
            onFailure(operation, e);
            throw e;
        }
    }

    private void onSuccess(String operation) {
        failureCount.set(0);
        state = State.CLOSED;
        log.debug("Circuit breaker for {} reset to CLOSED", operation);
    }

    private void onFailure(String operation, Exception e) {
        failureCount.incrementAndGet();
        lastFailureTime.set(System.currentTimeMillis());

        if (failureCount.get() >= FAILURE_THRESHOLD) {
            state = State.OPEN;
            log.error("Circuit breaker for {} opened due to {} failures", operation, failureCount.get());
        }
    }

    public State getState() {
        return state;
    }
}