package com.project_1.normalizer.service.resilience;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class RetryService {

    private static final int MAX_RETRIES = 3;
    private static final long INITIAL_DELAY = 1000; // 1 second

    public <T> T executeWithRetry(String operation, java.util.function.Supplier<T> supplier) throws Exception {
        Exception lastException = null;

        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                return supplier.get();
            } catch (Exception e) {
                lastException = e;
                log.warn("Attempt {} failed for {}: {}", attempt, operation, e.getMessage());

                if (attempt < MAX_RETRIES) {
                    try {
                        Thread.sleep(INITIAL_DELAY * attempt); // Exponential backoff
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Interrupted during retry", ie);
                    }
                }
            }
        }

        throw new RuntimeException("Operation " + operation + " failed after " + MAX_RETRIES + " attempts", lastException);
    }
}