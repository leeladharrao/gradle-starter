package com.example.demo.utils;

import org.awaitility.Awaitility;
import org.awaitility.core.ConditionTimeoutException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Utility class for waiting and polling asynchronous operations.
 *
 * <p>Thin wrapper around Awaitility that simplifies timeouts, polling intervals,
 * and exception handling for integration tests.
 *
 * Example usage:
 * <pre>
 *   AwaitUtils.waitUntil(
 *       () -> db2Helper.isAccountLinked(accountId),
 *       Duration.ofSeconds(120),
 *       Duration.ofSeconds(5)
 *   );
 * </pre>
 */
public final class AwaitUtils {

    private static final Logger log = LoggerFactory.getLogger(AwaitUtils.class);

    private AwaitUtils() {
        // Prevent instantiation
    }

    /**
     * Wait until the supplied condition evaluates to true or timeout occurs.
     *
     * @param condition       a Callable returning true when done
     * @param timeout         maximum wait duration
     * @param pollInterval    polling interval
     * @return true if condition passed before timeout, false otherwise
     */
    public static boolean waitUntil(Callable<Boolean> condition, Duration timeout, Duration pollInterval) {
        try {
            Awaitility.await()
                    .pollInterval(pollInterval)
                    .atMost(timeout)
                    .ignoreExceptions()
                    .until(condition);
            return true;
        } catch (ConditionTimeoutException e) {
            log.warn("Condition not met within timeout: {} seconds", timeout.toSeconds());
            return false;
        }
    }

    /**
     * Wait until the supplier returns a non-null value.
     *
     * @param supplier     function producing a value
     * @param timeout      maximum wait duration
     * @param pollInterval polling interval
     * @return the non-null value, or null if timeout occurs
     */
    public static <T> T waitForValue(Supplier<T> supplier, Duration timeout, Duration pollInterval) {
        try {
            return Awaitility.await()
                    .pollInterval(pollInterval)
                    .atMost(timeout)
                    .ignoreExceptions()
                    .until(supplier::get, value -> value != null);
        } catch (ConditionTimeoutException e) {
            log.warn("Timeout waiting for non-null value ({}s)", timeout.toSeconds());
            return null;
        }
    }

    /**
     * Wait for a fixed delay (useful between chained steps).
     *
     * @param seconds delay time in seconds
     */
    public static void sleepSeconds(long seconds) {
        try {
            log.debug("Sleeping for {} seconds...", seconds);
            TimeUnit.SECONDS.sleep(seconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
