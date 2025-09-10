package com.project_1.normalizer.service.resilience;

import com.project_1.normalizer.exception.StorageException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CircuitBreakerTest {

    private CircuitBreaker circuitBreaker;

    @BeforeEach
    void setUp() {
        circuitBreaker = new CircuitBreaker();
    }

    @Test
    void execute_Success_ReturnsResult() throws Exception {
        // Given
        String expected = "success";

        // When
        String result = circuitBreaker.execute("test", () -> expected);

        // Then
        assertEquals(expected, result);
        assertEquals(CircuitBreaker.State.CLOSED, circuitBreaker.getState());
    }

    @Test
    void execute_MultipleFailures_OpensCircuit() {
        // Given
        RuntimeException testException = new RuntimeException("Test failure");

        // When & Then
        for (int i = 0; i < 5; i++) {
            assertThrows(RuntimeException.class, () ->
                    circuitBreaker.execute("test", () -> {
                        throw testException;
                    }));
        }

        assertEquals(CircuitBreaker.State.OPEN, circuitBreaker.getState());

        // Verify circuit is open
        assertThrows(StorageException.class, () ->
                circuitBreaker.execute("test", () -> "should not execute"));
    }
}
