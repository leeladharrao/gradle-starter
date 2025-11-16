package com.example.demo.utils;

import com.example.demo.exceptions.TimeoutException;

public class WaitUtil {
    private static final long DEFAULT_TIMEOUT_MS = 30000;
    private static final long DEFAULT_POLL_INTERVAL_MS = 500;

    public static void waitForCondition(String description, ConditionChecker checker) {
        waitForCondition(description, checker, DEFAULT_TIMEOUT_MS, DEFAULT_POLL_INTERVAL_MS);
    }

    public static void waitForCondition(String description, ConditionChecker checker, long timeoutMs) {
        waitForCondition(description, checker, timeoutMs, DEFAULT_POLL_INTERVAL_MS);
    }

    public static void waitForCondition(String description, ConditionChecker checker,
                                        long timeoutMs, long pollIntervalMs) {
        long startTime = System.currentTimeMillis();
        long endTime = startTime + timeoutMs;

        while (System.currentTimeMillis() < endTime) {
            try {
                if (checker.check()) {
                    return;
                }
            } catch (Exception e) {
                LoggerUtil.warn("Condition check failed: " + e.getMessage());
            }

            try {
                Thread.sleep(pollIntervalMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new TimeoutException("Interrupted while waiting for: " + description, e);
            }
        }

        throw new TimeoutException("Timeout waiting for: " + description + " (waited " + timeoutMs + "ms)");
    }

    public static void sleep(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new TimeoutException("Sleep interrupted", e);
        }
    }

    @FunctionalInterface
    public interface ConditionChecker {
        boolean check() throws Exception;
    }
}

