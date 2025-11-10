package com.example.demo.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Utility class for wait and timeout operations
 * Provides retry logic and timeout handling
 */
@Component
@Slf4j
public class WaitHelper {

    @Value("${test.polling.timeout-ms:10000}")
    private Integer defaultTimeoutMs;

    /**
     * Retry operation with exponential backoff
     */
    public <T> T retryWithExponentialBackoff(
            RetryOperation<T> operation,
            int maxRetries,
            long initialDelayMs) {

        log.info("Starting retry with exponential backoff. Max retries: {}, Initial delay: {}ms",
                maxRetries, initialDelayMs);

        long delay = initialDelayMs;
        Exception lastException = null;

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                log.debug("Attempt {}/{}", attempt, maxRetries);
                return operation.execute();
            } catch (Exception e) {
                lastException = e;
                if (attempt < maxRetries) {
                    log.warn("Attempt {} failed. Retrying in {}ms", attempt, delay);
                    try {
                        Thread.sleep(delay);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Retry interrupted", ie);
                    }
                    delay = delay * 2; // Exponential backoff
                }
            }
        }

        log.error("All {} retry attempts failed", maxRetries);
        throw new RuntimeException("Retry failed after " + maxRetries + " attempts", lastException);
    }

    /**
     * Retry operation with fixed delay
     */
    public <T> T retryWithFixedDelay(
            RetryOperation<T> operation,
            int maxRetries,
            long delayMs) {

        log.info("Starting retry with fixed delay. Max retries: {}, Delay: {}ms",
                maxRetries, delayMs);

        Exception lastException = null;

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                log.debug("Attempt {}/{}", attempt, maxRetries);
                return operation.execute();
            } catch (Exception e) {
                lastException = e;
                if (attempt < maxRetries) {
                    log.warn("Attempt {} failed. Retrying in {}ms", attempt, delayMs);
                    sleep(delayMs);
                }
            }
        }

        log.error("All {} retry attempts failed", maxRetries);
        throw new RuntimeException("Retry failed after " + maxRetries + " attempts", lastException);
    }

    /**
     * Wait with timeout
     * Throws exception if timeout exceeded
     */
    public void waitWithTimeout(Long timeoutMs, Callable<Boolean> condition) {
        log.debug("Waiting with timeout: {}ms", timeoutMs);

        long startTime = System.currentTimeMillis();
        long elapsedTime = 0;

        while (elapsedTime < timeoutMs) {
            try {
                if (condition.call()) {
                    log.debug("Condition met in {}ms", elapsedTime);
                    return;
                }
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Wait interrupted", e);
            } catch (Exception e) {
                log.debug("Condition check failed, retrying...");
            }

            elapsedTime = System.currentTimeMillis() - startTime;
        }

        log.error("Timeout exceeded after {}ms", timeoutMs);
        throw new TimeoutException("Wait timeout exceeded after " + timeoutMs + "ms");
    }

    /**
     * Wait until timestamp
     */
    public void waitUntilTimestamp(LocalDateTime targetTime) {
        log.info("Waiting until: {}", targetTime);

        while (LocalDateTime.now().isBefore(targetTime)) {
            long remainingMs = ChronoUnit.MILLIS.between(LocalDateTime.now(), targetTime);
            if (remainingMs > 0) {
                try {
                    Thread.sleep(Math.min(remainingMs, 100));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Wait interrupted", e);
                }
            }
        }

        log.info("Target time reached");
    }

    /**
     * Wait for duration
     */
    public void waitForDuration(Long durationMs) {
        log.debug("Waiting for {}ms", durationMs);
        sleep(durationMs);
    }

    /**
     * Sleep with logging
     */
    public void sleep(Long durationMs) {
        try {
            log.trace("Sleep for {}ms", durationMs);
            Thread.sleep(durationMs);
        } catch (InterruptedException e) {
            log.error("Sleep interrupted", e);
            Thread.currentThread().interrupt();
            throw new RuntimeException("Sleep interrupted", e);
        }
    }

    /**
     * Calculate remaining time
     */
    public Long calculateRemainingTime(Long startTimeMs, Long timeoutMs) {
        long elapsedTime = System.currentTimeMillis() - startTimeMs;
        long remainingTime = timeoutMs - elapsedTime;
        return Math.max(0, remainingTime);
    }

    /**
     * Check if timeout exceeded
     */
    public boolean isTimeoutExceeded(Long startTimeMs, Long timeoutMs) {
        long elapsedTime = System.currentTimeMillis() - startTimeMs;
        return elapsedTime > timeoutMs;
    }

    /**
     * Get elapsed time
     */
    public Long getElapsedTime(Long startTimeMs) {
        return System.currentTimeMillis() - startTimeMs;
    }

    /**
     * Create timeout context
     */
    public TimeoutContext createTimeoutContext(Long timeoutMs) {
        return new TimeoutContext(timeoutMs);
    }

    /**
     * Get default timeout
     */
    public Long getDefaultTimeout() {
        return defaultTimeoutMs.longValue();
    }

    /**
     * Functional interface for retry operations
     */
    @FunctionalInterface
    public interface RetryOperation<T> {
        T execute() throws Exception;
    }

    /**
     * Functional interface for callable operations
     */
    @FunctionalInterface
    public interface Callable<T> {
        T call() throws Exception;
    }

    /**
     * Timeout context helper class
     */
    public static class TimeoutContext {
        private final Long timeoutMs;
        private final Long startTimeMs;

        public TimeoutContext(Long timeoutMs) {
            this.timeoutMs = timeoutMs;
            this.startTimeMs = System.currentTimeMillis();
        }

        public boolean isExceeded() {
            long elapsedTime = System.currentTimeMillis() - startTimeMs;
            return elapsedTime > timeoutMs;
        }

        public Long getRemainingTime() {
            long elapsedTime = System.currentTimeMillis() - startTimeMs;
            return Math.max(0, timeoutMs - elapsedTime);
        }

        public Long getElapsedTime() {
            return System.currentTimeMillis() - startTimeMs;
        }

        public void checkTimeout() {
            if (isExceeded()) {
                throw new TimeoutException("Timeout exceeded after " + timeoutMs + "ms");
            }
        }

        @Override
        public String toString() {
            return String.format(
                    "TimeoutContext{timeout=%dms, elapsed=%dms, remaining=%dms}",
                    timeoutMs, getElapsedTime(), getRemainingTime()
            );
        }
    }

    /**
     * Custom timeout exception
     */
    public static class TimeoutException extends RuntimeException {
        public TimeoutException(String message) {
            super(message);
        }
    }
}