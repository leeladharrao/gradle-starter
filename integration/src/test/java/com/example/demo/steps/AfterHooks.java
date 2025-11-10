package com.example.demo.steps;

import com.example.demo.model.TestContext;
import com.example.demo.utils.*;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Cucumber hook for post-test cleanup
 * Runs after each scenario to clean up test data and close connections
 */
@Component
@Slf4j
public class AfterHooks {

    private final TestContext testContext;
    private final PostgresQueryUtil postgresQueryUtil;
    private final DB2QueryUtil db2QueryUtil;
    private final WaitHelper waitHelper;

    public AfterHooks(TestContext testContext, PostgresQueryUtil postgresQueryUtil, DB2QueryUtil db2QueryUtil, WaitHelper waitHelper) {
        this.testContext = testContext;
        this.postgresQueryUtil = postgresQueryUtil;
        this.db2QueryUtil = db2QueryUtil;
        this.waitHelper = waitHelper;
    }

    /**
     * After hook - runs after each scenario
     * Performs cleanup and logs test results
     */
    @After(order = 10)
    public void afterScenario(Scenario scenario) {
        log.info("========== COMPLETING TEST SCENARIO ==========");
        log.info("Scenario: {}", scenario.getName());

        try {
            // Log test result
            logTestResult(scenario);

            // Perform cleanup
            performCleanup();

            // Close connections
            closeConnections();

            // Log test summary
            logTestSummary(scenario);

        } catch (Exception e) {
            log.error("Cleanup failed", e);
            testContext.markTestFailed("Cleanup failed: " + e.getMessage());
        }

        // Clear context for next scenario
        testContext.clear();
    }

    /**
     * Log test result
     */
    private void logTestResult(Scenario scenario) {
        log.info("Test Result: {}", scenario.getStatus());

        if (scenario.isFailed()) {
            log.error("Test FAILED: {}", scenario.getName());
            log.error("Error: {}", testContext.getErrorMessage());
        } else {
            log.info("Test PASSED: {}", scenario.getName());
        }
    }

    /**
     * Perform cleanup - delete test data from both databases
     */
    private void performCleanup() {
        log.info("Performing cleanup");

        try {
            Integer targetId = (Integer) testContext.getTestData("current_target_id");

            if (targetId != null) {
                // Delete from PostgreSQL
                try {
                    postgresQueryUtil.deleteAccount(targetId);
                    log.debug("Deleted account {} from PostgreSQL", targetId);
                } catch (Exception e) {
                    log.warn("Failed to delete from PostgreSQL", e);
                }

                // Delete from DB2
                try {
                    db2QueryUtil.deleteAccount(targetId);
                    log.debug("Deleted account {} from DB2", targetId);
                } catch (Exception e) {
                    log.warn("Failed to delete from DB2", e);
                }
            }

            log.info("Cleanup completed: ✓");

        } catch (Exception e) {
            log.warn("Cleanup encountered issues", e);
        }
    }

    /**
     * Close all connections
     */
    private void closeConnections() {
        log.debug("Closing database connections");

        try {
            // Connections will be returned to pool automatically
            // This is a placeholder for any explicit cleanup if needed
            log.debug("Connections closed: ✓");
        } catch (Exception e) {
            log.warn("Failed to close connections", e);
        }
    }

    /**
     * Log test summary
     */
    private void logTestSummary(Scenario scenario) {
        try {
            Long testStartTime = (Long) testContext.getTestData("test_start_time");
            if (testStartTime != null) {
                Long elapsedTime = System.currentTimeMillis() - testStartTime;
                log.info("Test Duration: {}ms", elapsedTime);
            }

            if (testContext.getCurrentAccount() != null) {
                log.info("Test Account: {}", testContext.getCurrentAccount());
            }

            if (testContext.getGeneratedTtpId() != null) {
                log.info("Generated TTPID: {}", testContext.getGeneratedTtpId());
            }

        } catch (Exception e) {
            log.debug("Could not log summary", e);
        }

        log.info("========== TEST SCENARIO COMPLETE ==========\n");
    }

    /**
     * After hook to handle failures with detailed logging
     */
    @After(order = 20)
    public void afterScenarioFailure(Scenario scenario) {
        if (scenario.isFailed()) {
            log.error("SCENARIO FAILED: {}", scenario.getName());
            log.error("Exception: {}", testContext.getErrorMessage());

            // Log context for debugging
            log.error("Test Context at failure:");
            log.error("  Current Account: {}", testContext.getCurrentAccount());
            log.error("  PostgreSQL Account: {}", testContext.getPostgresAccount());
            log.error("  DB2 Account: {}", testContext.getDb2Account());
            log.error("  Generated TTPID: {}", testContext.getGeneratedTtpId());

            // Optionally save test data for investigation
            saveFailureDebugData();
        }
    }

    /**
     * Save debug data for failed tests
     */
    private void saveFailureDebugData() {
        try {
            log.debug("Saving debug data for failed test");

            // Could write to file or database for analysis
            // For now, just log comprehensive state

            if (testContext.getCurrentAccount() != null) {
                log.debug("Account Details: {}", testContext.getCurrentAccount());
            }

            if (testContext.getKafkaMessagePayload() != null) {
                log.debug("Kafka Payload: {}", testContext.getKafkaMessagePayload());
            }

            if (testContext.getKafkaHeaders() != null) {
                log.debug("Kafka Headers: {}", testContext.getKafkaHeaders());
            }

        } catch (Exception e) {
            log.debug("Could not save debug data", e);
        }
    }

    /**
     * After hook to wait before next test
     * Prevents test pollution from async operations
     */
    @After(order = 30)
    public void waitBeforeNextTest() {
        try {
            // Small delay to allow async operations to complete
            waitHelper.wait(500L);
        } catch (Exception e) {
            log.debug("Wait interrupted", e);
        }
    }
}