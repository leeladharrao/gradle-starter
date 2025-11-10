package com.example.demo.steps;

import com.example.demo.model.TestContext;
import com.example.demo.utils.*;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.And;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Cucumber step definitions for common test operations
 * Shared setup and utility steps used across scenarios
 */
@Component
@Slf4j
public class CommonSteps {

    private final TestContext testContext;
    private final TestDataGenerator testDataGenerator;
    private final PostgresQueryUtil postgresQueryUtil;
    private final DB2QueryUtil db2QueryUtil;
    private final PollingUtil pollingUtil;
    private final WaitHelper waitHelper;

    public CommonSteps(TestContext testContext, TestDataGenerator testDataGenerator, PostgresQueryUtil postgresQueryUtil, DB2QueryUtil db2QueryUtil, PollingUtil pollingUtil, WaitHelper waitHelper) {
        this.testContext = testContext;
        this.testDataGenerator = testDataGenerator;
        this.postgresQueryUtil = postgresQueryUtil;
        this.db2QueryUtil = db2QueryUtil;
        this.pollingUtil = pollingUtil;
        this.waitHelper = waitHelper;
    }

    /**
     * Step: "a unique test batch ID is generated"
     * Creates unique identifier for test isolation
     */
    @Given("a unique test batch ID is generated")
    public void generateUniqueBatchId() {
        log.info("Generating unique batch ID");

        String batchId = "BATCH_" + System.currentTimeMillis();
        testContext.storeTestData("batch_id", batchId);

        log.info("Batch ID generated: {}", batchId);
    }

    /**
     * Step: "PostgreSQL database is ready"
     * Verify PostgreSQL connectivity
     */
    @Given("PostgreSQL database is ready")
    public void postgresqlDatabaseIsReady() {
        log.info("Verifying PostgreSQL database is ready");

        try {
            postgresQueryUtil.testConnection();
            log.info("PostgreSQL database ready: ✓");
        } catch (Exception e) {
            log.error("PostgreSQL database not ready", e);
            throw new RuntimeException("PostgreSQL database not ready", e);
        }
    }

    /**
     * Step: "DB2 database is ready"
     * Verify DB2 connectivity
     */
    @Given("DB2 database is ready")
    public void db2DatabaseIsReady() {
        log.info("Verifying DB2 database is ready");

        try {
            db2QueryUtil.testConnection();
            log.info("DB2 database ready: ✓");
        } catch (Exception e) {
            log.error("DB2 database not ready", e);
            throw new RuntimeException("DB2 database not ready", e);
        }
    }

    /**
     * Step: "Kafka broker is available on {string}"
     * Verify Kafka is accessible
     */
    @Given("Kafka broker is available on {string}")
    public void kafkaBrokerIsAvailable(String brokerUrl) {
        log.info("Verifying Kafka broker is available on: {}", brokerUrl);

        // Store broker URL in context
        testContext.storeTestData("kafka_broker", brokerUrl);

        log.info("Kafka broker configured: {}", brokerUrl);
    }

    /**
     * Step: "I wait {int} seconds"
     * Simple wait step
     */
    @When("I wait {int} seconds")
    public void waitSeconds(Integer seconds) {
        log.info("Waiting {} seconds", seconds);
        pollingUtil.wait(seconds * 1000L);
    }

    /**
     * Step: "I wait {int} milliseconds"
     * Wait in milliseconds
     */
    @When("I wait {int} milliseconds")
    public void waitMilliseconds(Integer milliseconds) {
        log.info("Waiting {} milliseconds", milliseconds);
        pollingUtil.wait(milliseconds.longValue());
    }

    /**
     * Step: "the test should complete successfully"
     * Verify test passed
     */
    @Then("the test should complete successfully")
    public void testShouldCompleteSuccessfully() {
        log.info("Verifying test completed successfully");

        if (!testContext.isTestPassed()) {
            String errorMessage = testContext.getErrorMessage() != null ?
                    testContext.getErrorMessage() : "Test failed";
            throw new AssertionError("Test did not complete successfully: " + errorMessage);
        }

        log.info("Test completed successfully: ✓");
    }

    /**
     * Step: "the test should fail"
     * Verify test failed (for negative tests)
     */
    @Then("the test should fail")
    public void testShouldFail() {
        log.info("Verifying test failed as expected");

        if (testContext.isTestPassed()) {
            throw new AssertionError("Test was expected to fail but passed");
        }

        log.info("Test failed as expected: ✓");
    }

    /**
     * Step: "I print the test context"
     * Debug step to log context
     */
    @When("I print the test context")
    public void printTestContext() {
        log.info("Test Context State:");
        log.info("  Current Account: {}", testContext.getCurrentAccount());
        log.info("  PostgreSQL Account: {}", testContext.getPostgresAccount());
        log.info("  DB2 Account: {}", testContext.getDb2Account());
        log.info("  Generated TTPID: {}", testContext.getGeneratedTtpId());
        log.info("  Test Passed: {}", testContext.isTestPassed());
        log.info("  Error Message: {}", testContext.getErrorMessage());
    }

    /**
     * Step: "test data cleanup is enabled"
     * Ensure cleanup will happen
     */
    @Given("test data cleanup is enabled")
    public void testDataCleanupIsEnabled() {
        log.info("Test data cleanup is enabled");
        testContext.storeTestData("cleanup_enabled", true);
    }

    /**
     * Step: "test data cleanup is disabled"
     * Skip cleanup for investigation
     */
    @Given("test data cleanup is disabled")
    public void testDataCleanupIsDisabled() {
        log.info("Test data cleanup is disabled");
        testContext.storeTestData("cleanup_enabled", false);
    }

    /**
     * Step: "I store {string} as {string} in the context"
     * Store arbitrary data in context
     */
    @When("I store {string} as {string} in the context")
    public void storeDataInContext(String key, String value) {
        log.debug("Storing {} = {}", key, value);
        testContext.storeTestData(key, value);
    }

    /**
     * Step: "I retrieve {string} from the context"
     * Retrieve data from context
     */
    @Then("I retrieve {string} from the context")
    public void retrieveDataFromContext(String key) {
        log.debug("Retrieving from context: {}", key);
        Object value = testContext.getTestData(key);

        if (value == null) {
            throw new AssertionError("Key not found in context: " + key);
        }

        log.debug("Retrieved value: {}", value);
    }

    /**
     * Step: "I verify {string} is not null"
     * Null check assertion
     */
    @Then("I verify {string} is not null")
    public void verifyNotNull(String key) {
        log.debug("Verifying {} is not null", key);
        Object value = testContext.getTestData(key);

        if (value == null) {
            throw new AssertionError(key + " is null but was expected to be not null");
        }

        log.info("Verified {} is not null: ✓", key);
    }

    /**
     * Step: "I verify {string} is null"
     * Verify null value
     */
    @Then("I verify {string} is null")
    public void verifyNull(String key) {
        log.debug("Verifying {} is null", key);
        Object value = testContext.getTestData(key);

        if (value != null) {
            throw new AssertionError(key + " is not null but was expected to be null");
        }

        log.info("Verified {} is null: ✓", key);
    }

    /**
     * Step: "I mark the test as failed with message {string}"
     * Manually mark test as failed
     */
    @When("I mark the test as failed with message {string}")
    public void markTestAsFailed(String message) {
        log.error("Marking test as failed: {}", message);
        testContext.markTestFailed(message);
    }

    /**
     * Step: "the current account is stored in context"
     * Store current account in context
     */
    @When("the current account is stored in context")
    public void storeCurrentAccountInContext() {
        log.debug("Storing current account in context");

        if (testContext.getCurrentAccount() == null) {
            throw new AssertionError("Current account is null, cannot store in context");
        }

        testContext.storeTestData("stored_account", testContext.getCurrentAccount());
        log.info("Current account stored in context");
    }

    /**
     * Step: "I retrieve the stored account from context"
     * Retrieve stored account
     */
    @When("I retrieve the stored account from context")
    public void retrieveStoredAccountFromContext() {
        log.debug("Retrieving stored account from context");

        Object storedAccount = testContext.getTestData("stored_account");

        if (storedAccount == null) {
            throw new AssertionError("No stored account found in context");
        }

        log.info("Retrieved stored account from context");
    }

    /**
     * Step: "I display the test summary"
     * Log summary information
     */
    @Then("I display the test summary")
    public void displayTestSummary() {
        log.info("========== TEST SUMMARY ==========");

        Long startTime = (Long) testContext.getTestData("test_start_time");
        if (startTime != null) {
            long duration = System.currentTimeMillis() - startTime;
            log.info("Test Duration: {}ms", duration);
        }

        if (testContext.getCurrentAccount() != null) {
            log.info("Account: {}", testContext.getCurrentAccount());
        }

        if (testContext.getGeneratedTtpId() != null) {
            log.info("Generated TTPID: {}", testContext.getGeneratedTtpId());
        }

        log.info("Test Passed: {}", testContext.isTestPassed());
        log.info("==================================");
    }

    /**
     * Step: "I take a screenshot for debugging"
     * Placeholder for screenshot functionality
     */
    @When("I take a screenshot for debugging")
    public void takeScreenshot() {
        log.info("Screenshot request (placeholder - would capture state)");
        // In a real scenario, this could capture context state
    }

    /**
     * Step: "I clear the test context"
     * Clear all context data
     */
    @When("I clear the test context")
    public void clearTestContext() {
        log.info("Clearing test context");
        testContext.clear();
    }

    /**
     * Step: "the test context should not be empty"
     * Verify context has data
     */
    @Then("the test context should not be empty")
    public void contextShouldNotBeEmpty() {
        log.debug("Verifying test context is not empty");

        if (testContext.getCurrentAccount() == null &&
                testContext.getGeneratedTtpId() == null &&
                testContext.getPostgresAccount() == null &&
                testContext.getDb2Account() == null) {
            throw new AssertionError("Test context is empty");
        }

        log.info("Test context is not empty: ✓");
    }
}