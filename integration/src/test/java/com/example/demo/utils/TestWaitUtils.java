package com.example.demo.utils;

import com.example.demo.config.ConfigProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Utility class for handling asynchronous waits and polling in tests
 * Essential for testing Kafka consumption and async DB updates
 */
public class TestWaitUtils {
    private static final Logger logger = LoggerFactory.getLogger(TestWaitUtils.class);
    private static final long DEFAULT_TIMEOUT = ConfigProvider.getInstance().getTestWaitTimeout();
    private static final long DEFAULT_POLL_INTERVAL = ConfigProvider.getInstance().getTestWaitPollInterval();

    /**
     * Wait until a condition is true or timeout occurs
     */
    public static void waitUntil(Supplier<Boolean> condition, long timeoutMs, long pollIntervalMs)
            throws InterruptedException {
        long startTime = System.currentTimeMillis();

        while (!condition.get()) {
            long elapsedTime = System.currentTimeMillis() - startTime;

            if (elapsedTime >= timeoutMs) {
                throw new TimeoutException(
                        String.format("Condition not met within %d ms", timeoutMs)
                );
            }

            Thread.sleep(pollIntervalMs);
            logger.debug("Waiting... elapsed: {}ms", elapsedTime);
        }

        logger.info("Condition met after {} ms", System.currentTimeMillis() - startTime);
    }

    /**
     * Wait with default timeout and poll interval
     */
    public static void waitUntil(Supplier<Boolean> condition) throws InterruptedException {
        waitUntil(condition, DEFAULT_TIMEOUT, DEFAULT_POLL_INTERVAL);
    }

    /**
     * Wait with custom timeout, using default poll interval
     */
    public static void waitUntil(Supplier<Boolean> condition, long timeoutMs)
            throws InterruptedException {
        waitUntil(condition, timeoutMs, DEFAULT_POLL_INTERVAL);
    }

    /**
     * Wait for a value to appear in the database or reach a certain state
     */
    public static <T> T waitForValue(Supplier<T> valueSupplier,
                                     Supplier<Boolean> condition,
                                     long timeoutMs) throws InterruptedException {
        long startTime = System.currentTimeMillis();
        T value;

        while (true) {
            value = valueSupplier.get();

            if (condition.get()) {
                logger.info("Value condition met after {} ms", System.currentTimeMillis() - startTime);
                return value;
            }

            long elapsedTime = System.currentTimeMillis() - startTime;
            if (elapsedTime >= timeoutMs) {
                throw new TimeoutException(
                        String.format("Value condition not met within %d ms", timeoutMs)
                );
            }

            Thread.sleep(DEFAULT_POLL_INTERVAL);
        }
    }

    /**
     * Wait for a specific value to be present
     */
    public static void waitForValuePresent(Supplier<Object> valueSupplier, long timeoutMs)
            throws InterruptedException {
        waitForValue(valueSupplier, () -> valueSupplier.get() != null, timeoutMs);
    }

    /**
     * Wait for a specific value to be present (using default timeout)
     */
    public static void waitForValuePresent(Supplier<Object> valueSupplier)
            throws InterruptedException {
        waitForValuePresent(valueSupplier, DEFAULT_TIMEOUT);
    }

    /**
     * Wait for message processing (typically a few seconds)
     */
    public static void waitForMessageProcessing() throws InterruptedException {
        long processingTime = 2000; // 2 seconds for Kafka message processing
        logger.info("Waiting for message processing...");
        Thread.sleep(processingTime);
    }

    /**
     * Wait for batch processing
     */
    public static void waitForBatchProcessing(int messageCount) throws InterruptedException {
        long processingTime = Math.max(5000, messageCount * 500); // At least 5 seconds
        logger.info("Waiting for batch processing ({} messages)...", messageCount);
        Thread.sleep(processingTime);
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