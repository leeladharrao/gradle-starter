package com.example.demo.steps;

import com.example.demo.model.TestContext;
import com.example.demo.utils.DB2QueryUtil;
import com.example.demo.utils.PollingUtil;
import com.example.demo.utils.WaitHelper;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.And;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Cucumber step definitions for processing wait and polling operations
 * Handles async processing and verification timing
 */
@Component
@Slf4j
public class ProcessingWaitSteps {

    private final TestContext testContext;
    private final PollingUtil pollingUtil;
    private final WaitHelper waitHelper;
    private final DB2QueryUtil db2QueryUtil;

    public ProcessingWaitSteps(TestContext testContext, PollingUtil pollingUtil, WaitHelper waitHelper, DB2QueryUtil db2QueryUtil) {
        this.testContext = testContext;
        this.pollingUtil = pollingUtil;
        this.waitHelper = waitHelper;
        this.db2QueryUtil = db2QueryUtil;
    }

    /**
     * Step: "I wait up to {int} seconds for the application to process the event"
     * Wait for async processing with polling
     */
    @When("I wait up to {int} seconds for the application to process the event")
    public void waitForApplicationProcessing(Integer seconds) {
        log.info("Waiting up to {} seconds for application processing", seconds);

        Integer targetId = (Integer) testContext.getTestData("current_target_id");

        if (targetId == null) {
            throw new AssertionError("No target ID in context");
        }

        long timeoutMs = seconds * 1000L;

        try {
            pollingUtil.pollUntilConditionWithCustomTimeout(
                    () -> {
                        boolean exists = db2QueryUtil.accountExists(targetId);
                        if (exists) {
                            log.debug("Account {} found in DB2", targetId);
                        } else {
                            log.debug("Account {} not yet in DB2, retrying...", targetId);
                        }
                        return exists;
                    },
                    "Account " + targetId + " synced to DB2",
                    timeoutMs
            );

            log.info("Application processing completed successfully: ✓");
        } catch (Exception e) {
            log.error("Application processing timeout or failed", e);
            testContext.markTestFailed("Processing failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Step: "I wait up to {int} seconds for the account to be synced with TTPID"
     * Wait for account with TTPID in DB2
     */
    @When("I wait up to {int} seconds for the account to be synced with TTPID")
    public void waitForAccountSyncWithTtpId(Integer seconds) {
        log.info("Waiting up to {} seconds for account sync with TTPID", seconds);

        Integer targetId = (Integer) testContext.getTestData("current_target_id");

        if (targetId == null) {
            throw new AssertionError("No target ID in context");
        }

        long timeoutMs = seconds * 1000L;

        try {
            pollingUtil.pollUntilConditionWithCustomTimeout(
                    () -> {
                        boolean hasTtpId = db2QueryUtil.accountHasTtpId(targetId);
                        if (hasTtpId) {
                            log.debug("Account {} has TTPID in DB2", targetId);
                        } else {
                            boolean exists = db2QueryUtil.accountExists(targetId);
                            if (!exists) {
                                log.debug("Account {} not yet in DB2", targetId);
                            } else {
                                log.debug("Account {} exists but TTPID not set", targetId);
                            }
                        }
                        return hasTtpId;
                    },
                    "Account " + targetId + " synced to DB2 with TTPID",
                    timeoutMs
            );

            // Retrieve and store TTPID
            String ttpId = db2QueryUtil.getTtpIdForAccount(targetId);
            testContext.setGeneratedTtpId(ttpId);

            log.info("Account synced with TTPID: {} : ✓", ttpId);
        } catch (Exception e) {
            log.error("Account sync with TTPID timeout or failed", e);
            testContext.markTestFailed("Sync failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Step: "I wait for Kafka message to be consumed"
     * Wait for message consumption
     */
    @When("I wait for Kafka message to be consumed")
    public void waitForKafkaConsumption() {
        log.info("Waiting for Kafka message to be consumed");

        pollingUtil.wait(1000L); // Default wait
    }

    /**
     * Step: "I polling DB2 for account synchronization"
     * Poll DB2 for account
     */
    @When("I polling DB2 for account synchronization")
    public void pollDb2ForAccountSync() {
        log.info("Polling DB2 for account synchronization");

        Integer targetId = (Integer) testContext.getTestData("current_target_id");

        if (targetId == null) {
            throw new AssertionError("No target ID in context");
        }

        pollingUtil.pollUntilAccountInDb2(targetId, db2QueryUtil);
    }

    /**
     * Step: "I retry the operation {int} times with {int} second delay"
     * Retry operation with delay
     */
    @When("I retry the operation {int} times with {int} second delay")
    public void retryOperation(Integer retries, Integer delaySecs) {
        log.info("Retrying operation {} times with {} second delay", retries, delaySecs);

        try {
            waitHelper.retryWithFixedDelay(
                    () -> {
                        // Placeholder operation - can be customized
                        log.debug("Retry attempt");
                        return true;
                    },
                    retries,
                    delaySecs * 1000L
            );

            log.info("Retry operation completed successfully");
        } catch (Exception e) {
            log.error("Retry operation failed", e);
            throw e;
        }
    }

    /**
     * Step: "I retry with exponential backoff {int} times"
     * Retry with exponential backoff
     */
    @When("I retry with exponential backoff {int} times")
    public void retryWithBackoff(Integer maxRetries) {
        log.info("Retrying with exponential backoff {} times", maxRetries);

        try {
            waitHelper.retryWithExponentialBackoff(
                    () -> {
                        log.debug("Exponential backoff retry attempt");
                        return true;
                    },
                    maxRetries,
                    500L  // Initial delay 500ms
            );

            log.info("Exponential backoff retry completed successfully");
        } catch (Exception e) {
            log.error("Exponential backoff retry failed", e);
            throw e;
        }
    }

    /**
     * Step: "I wait until the account appears in DB2"
     * Simple wait until appearance
     */
    @When("I wait until the account appears in DB2")
    public void waitUntilAccountAppears() {
        log.info("Waiting until account appears in DB2");

        Integer targetId = (Integer) testContext.getTestData("current_target_id");

        if (targetId == null) {
            throw new AssertionError("No target ID in context");
        }

        pollingUtil.pollUntilAccountInDb2(targetId, db2QueryUtil);
        log.info("Account appeared in DB2: ✓");
    }

    /**
     * Step: "I wait until the TTPID is populated in DB2"
     * Wait for TTPID population
     */
    @When("I wait until the TTPID is populated in DB2")
    public void waitUntilTtpIdPopulated() {
        log.info("Waiting until TTPID is populated in DB2");

        Integer targetId = (Integer) testContext.getTestData("current_target_id");

        if (targetId == null) {
            throw new AssertionError("No target ID in context");
        }

        pollingUtil.pollUntilAccountInDb2WithTtpId(targetId, db2QueryUtil);

        String ttpId = db2QueryUtil.getTtpIdForAccount(targetId);
        testContext.setGeneratedTtpId(ttpId);

        log.info("TTPID populated: {} : ✓", ttpId);
    }

    /**
     * Step: "I wait {int} milliseconds before checking"
     * Wait before next operation
     */
    @When("I wait {int} milliseconds before checking")
    public void waitBeforeChecking(Integer milliseconds) {
        log.info("Waiting {} milliseconds before checking", milliseconds);
        pollingUtil.wait(milliseconds.longValue());
    }

    /**
     * Step: "the processing should complete within {int} seconds"
     * Verify processing completed in time
     */
    @Then("the processing should complete within {int} seconds")
    public void processingCompletedWithinTime(Integer seconds) {
        log.info("Verifying processing completed within {} seconds", seconds);

        Long startTime = (Long) testContext.getTestData("test_start_time");

        if (startTime == null) {
            log.warn("No start time in context");
            return;
        }

        long elapsedMs = System.currentTimeMillis() - startTime;
        long maxMs = seconds * 1000L;

        if (elapsedMs > maxMs) {
            throw new AssertionError("Processing exceeded timeout. Elapsed: " + elapsedMs +
                    "ms, Max: " + maxMs + "ms");
        }

        log.info("Processing completed within {} seconds: ✓", seconds);
    }

    /**
     * Step: "I check the processing status"
     * Check current status
     */
    @When("I check the processing status")
    public void checkProcessingStatus() {
        log.info("Checking processing status");

        Integer targetId = (Integer) testContext.getTestData("current_target_id");

        if (targetId == null) {
            log.warn("No target ID in context");
            return;
        }

        boolean exists = db2QueryUtil.accountExists(targetId);
        boolean hasTtpId = exists && db2QueryUtil.accountHasTtpId(targetId);

        log.info("Processing Status:");
        log.info("  Account in DB2: {}", exists);
        log.info("  TTPID set: {}", hasTtpId);

        testContext.storeTestData("account_in_db2", exists);
        testContext.storeTestData("ttpid_set", hasTtpId);
    }

    /**
     * Step: "the account status should be {string}"
     * Verify account status
     */
    @Then("the account status should be {string}")
    public void verifyAccountStatus(String status) {
        log.info("Verifying account status: {}", status);

        Boolean accountInDb2 = (Boolean) testContext.getTestData("account_in_db2");
        Boolean ttipSet = (Boolean) testContext.getTestData("ttpid_set");

        if ("synced".equalsIgnoreCase(status)) {
            if (accountInDb2 == null || !accountInDb2) {
                throw new AssertionError("Account not synced to DB2");
            }
        } else if ("enriched".equalsIgnoreCase(status)) {
            if (ttipSet == null || !ttipSet) {
                throw new AssertionError("Account not enriched (TTPID not set)");
            }
        }

        log.info("Account status verified: {} : ✓", status);
    }
}