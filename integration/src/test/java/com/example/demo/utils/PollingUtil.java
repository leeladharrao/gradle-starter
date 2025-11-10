package com.example.demo.utils;

import lombok.extern.slf4j.Slf4j;
import org.awaitility.Awaitility;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

/**
 * Utility class for polling with Awaitility
 * Provides methods to wait for async operations to complete
 */
@Component
@Slf4j
public class PollingUtil {

    @Value("${test.polling.max-attempts:20}")
    private Integer maxAttempts;

    @Value("${test.polling.delay-ms:500}")
    private Integer delayMs;

    @Value("${test.polling.timeout-ms:10000}")
    private Integer timeoutMs;

    /**
     * Poll until condition is true
     * Uses Awaitility for robust async waiting
     */
    public void pollUntilCondition(Callable<Boolean> condition, String description) {
        log.info("Starting poll for: {}", description);

        try {
            Awaitility.await()
                    .pollInterval(Duration.ofMillis(delayMs))
                    .atMost(Duration.ofMillis(timeoutMs))
                    .failFast(() -> Thread.currentThread().isInterrupted())
                    .ignoreExceptions()
                    .until(condition);

            log.info("Poll succeeded: {}", description);
        } catch (Exception e) {
            log.error("Poll failed for: {}", description, e);
            throw new RuntimeException("Poll failed: " + description, e);
        }
    }

    /**
     * Poll until DB2 has the account with TTPID
     */
    public void pollUntilAccountInDb2WithTtpId(Integer targetId, DB2QueryUtil db2Util) {
        log.info("Polling DB2 for account with TTPID: {}", targetId);

        pollUntilCondition(
                () -> {
                    boolean exists = db2Util.accountExists(targetId);
                    boolean hasTtpId = exists && db2Util.accountHasTtpId(targetId);

                    if (!exists) {
                        log.debug("Account {} not yet in DB2", targetId);
                    } else if (!hasTtpId) {
                        log.debug("Account {} exists but TTPID not set", targetId);
                    } else {
                        log.debug("Account {} exists with TTPID in DB2", targetId);
                    }

                    return hasTtpId;
                },
                "Account " + targetId + " exists in DB2 with TTPID"
        );
    }

    /**
     * Poll until account exists in DB2
     */
    public void pollUntilAccountInDb2(Integer targetId, DB2QueryUtil db2Util) {
        log.info("Polling DB2 for account: {}", targetId);

        pollUntilCondition(
                () -> {
                    boolean exists = db2Util.accountExists(targetId);
                    if (!exists) {
                        log.debug("Account {} not yet in DB2", targetId);
                    }
                    return exists;
                },
                "Account " + targetId + " exists in DB2"
        );
    }

    /**
     * Poll with custom timeout
     */
    public void pollUntilConditionWithCustomTimeout(
            Callable<Boolean> condition,
            String description,
            Long timeoutMs) {

        log.info("Starting poll with custom timeout {}ms for: {}", timeoutMs, description);

        try {
            Awaitility.await()
                    .pollInterval(Duration.ofMillis(delayMs))
                    .atMost(Duration.ofMillis(timeoutMs))
                    .ignoreExceptions()
                    .until(condition);

            log.info("Poll succeeded: {}", description);
        } catch (Exception e) {
            log.error("Poll failed for: {}", description, e);
            throw new RuntimeException("Poll failed: " + description, e);
        }
    }

    /**
     * Poll with custom delay and timeout
     */
    public void pollUntilConditionWithCustomDelayAndTimeout(
            Callable<Boolean> condition,
            String description,
            Long delayMs,
            Long timeoutMs) {

        log.info("Starting poll with delay {}ms and timeout {}ms for: {}",
                delayMs, timeoutMs, description);

        try {
            Awaitility.await()
                    .pollInterval(Duration.ofMillis(delayMs))
                    .atMost(Duration.ofMillis(timeoutMs))
                    .ignoreExceptions()
                    .until(condition);

            log.info("Poll succeeded: {}", description);
        } catch (Exception e) {
            log.error("Poll failed for: {}", description, e);
            throw new RuntimeException("Poll failed: " + description, e);
        }
    }

    /**
     * Poll and get result
     */
    public <T> T pollUntilResultNotNull(Callable<T> supplier, String description) {
        log.info("Polling until result is not null: {}", description);

        try {
            T result = Awaitility.await()
                    .pollInterval(Duration.ofMillis(delayMs))
                    .atMost(Duration.ofMillis(timeoutMs))
                    .ignoreExceptions()
                    .until(supplier, val -> val != null);  // ✅ renamed from result -> val

            log.info("Poll succeeded with result: {}", description);
            return result;
        } catch (Exception e) {
            log.error("Poll failed for: {}", description, e);
            throw new RuntimeException("Poll failed: " + description, e);
        }
    }

    /**
     * Simple wait/sleep
     */
    public void wait(Long delayMs) {
        try {
            log.debug("Waiting for {}ms", delayMs);
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            log.error("Wait interrupted", e);
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Wait with TimeUnit
     */
    public void wait(Integer duration, TimeUnit unit) {
        try {
            log.debug("Waiting for {} {}", duration, unit);
            unit.sleep(duration);
        } catch (InterruptedException e) {
            log.error("Wait interrupted", e);
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Poll with detailed logging
     */
    public void pollWithDetailedLogging(
            Callable<Boolean> condition,
            String description,
            Runnable onEachAttempt) {

        log.info("Starting poll with detailed logging for: {}", description);

        try {
            Awaitility.await()
                    .pollInterval(Duration.ofMillis(delayMs))
                    .atMost(Duration.ofMillis(timeoutMs))
                    .ignoreExceptions()
                    .pollInSameThread()
                    .until(() -> {
                        onEachAttempt.run();
                        return condition.call();
                    });

            log.info("Poll succeeded: {}", description);
        } catch (Exception e) {
            log.error("Poll failed for: {}", description, e);
            throw new RuntimeException("Poll failed: " + description, e);
        }
    }

    /**
     * Get default timeout in milliseconds
     */
    public Long getDefaultTimeout() {
        return timeoutMs.longValue();
    }

    /**
     * Get default delay in milliseconds
     */
    public Long getDefaultDelay() {
        return delayMs.longValue();
    }

    /**
     * Get max attempts
     */
    public Integer getMaxAttempts() {
        return maxAttempts;
    }

    /**
     * Reset to defaults (useful for testing configuration)
     */
    public void resetToDefaults() {
        log.info("Resetting polling to defaults");
        // These are set from properties, but this method allows manual reset if needed
    }
}