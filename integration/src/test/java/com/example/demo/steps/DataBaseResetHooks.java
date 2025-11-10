package com.example.demo.steps;

import com.example.demo.config.TestPropertiesConfig;
import com.example.demo.utils.DB2QueryUtil;
import com.example.demo.utils.PostgresQueryUtil;
import io.cucumber.java.Before;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Cucumber hook for database reset operations
 * Provides granular control over database state management
 */
@Component
@Slf4j
public class DataBaseResetHooks {

    private final PostgresQueryUtil postgresQueryUtil;
    private final DB2QueryUtil db2QueryUtil;
    private final TestPropertiesConfig testPropertiesConfig;

    public DataBaseResetHooks(PostgresQueryUtil postgresQueryUtil, DB2QueryUtil db2QueryUtil, TestPropertiesConfig testPropertiesConfig) {
        this.postgresQueryUtil = postgresQueryUtil;
        this.db2QueryUtil = db2QueryUtil;
        this.testPropertiesConfig = testPropertiesConfig;
    }

    /**
     * Before hook with tag support
     * Only runs for scenarios with specific tags
     */
    @Before(value = "@database-reset", order = 8)
    public void resetDatabaseBeforeScenario() {
        log.info("Resetting databases before scenario (tagged: @database-reset)");

        try {
            resetPostgres();
            resetDb2();
            log.info("Database reset completed: ✓");
        } catch (Exception e) {
            log.error("Database reset failed", e);
            throw new RuntimeException("Database reset failed", e);
        }
    }

    /**
     * Before hook for cleanup verification
     * Ensures databases are in clean state
     */
    @Before(value = "@database-verify-clean", order = 7)
    public void verifyDatabasesClean() {
        log.info("Verifying databases are clean");

        try {
            verifyPostgresClean();
            verifyDb2Clean();
            log.info("Database verification completed: ✓");
        } catch (Exception e) {
            log.error("Database verification failed", e);
            throw new RuntimeException("Database verification failed", e);
        }
    }

    /**
     * After hook for selective cleanup
     * Only cleanup if scenario passed
     */
    @After(value = "@cleanup-on-pass", order = 15)
    public void cleanupOnPass(Scenario scenario) {
        if (!scenario.isFailed()) {
            log.info("Cleaning up after passed scenario (tagged: @cleanup-on-pass)");
            try {
                resetPostgres();
                resetDb2();
                log.info("Cleanup on pass completed: ✓");
            } catch (Exception e) {
                log.warn("Cleanup on pass encountered issues", e);
            }
        } else {
            log.info("Skipping cleanup - scenario failed (tagged: @cleanup-on-pass)");
        }
    }

    /**
     * After hook for selective cleanup
     * Only cleanup if scenario failed (keep data for investigation)
     */
    @After(value = "@preserve-on-fail", order = 14)
    public void preserveOnFail(Scenario scenario) {
        if (scenario.isFailed()) {
            log.warn("Preserving test data for investigation (tagged: @preserve-on-fail)");
            log.warn("Manual cleanup may be required");
        } else {
            log.info("Cleaning up after passed scenario (tagged: @preserve-on-fail)");
            try {
                resetPostgres();
                resetDb2();
            } catch (Exception e) {
                log.warn("Cleanup encountered issues", e);
            }
        }
    }

    /**
     * Reset PostgreSQL test data
     */
    private void resetPostgres() {
        if (testPropertiesConfig.getPostgres().getResetDataAfterTest()) {
            log.debug("Resetting PostgreSQL test data");
            try {
                postgresQueryUtil.truncateTestData();
                log.debug("PostgreSQL reset: ✓");
            } catch (Exception e) {
                log.error("Failed to reset PostgreSQL", e);
                throw e;
            }
        } else {
            log.debug("PostgreSQL reset disabled in configuration");
        }
    }

    /**
     * Reset DB2 test data
     */
    private void resetDb2() {
        if (testPropertiesConfig.getDb2().getResetDataAfterTest()) {
            log.debug("Resetting DB2 test data");
            try {
                db2QueryUtil.truncateTestData();
                log.debug("DB2 reset: ✓");
            } catch (Exception e) {
                log.error("Failed to reset DB2", e);
                throw e;
            }
        } else {
            log.debug("DB2 reset disabled in configuration");
        }
    }

    /**
     * Verify PostgreSQL is clean
     */
    private void verifyPostgresClean() {
        try {
            int accountCount = countPostgresAccounts();
            if (accountCount > 0) {
                log.warn("PostgreSQL has {} test accounts", accountCount);
                // Optionally auto-clean
                resetPostgres();
            } else {
                log.debug("PostgreSQL is clean: ✓");
            }
        } catch (Exception e) {
            log.error("Failed to verify PostgreSQL", e);
            throw e;
        }
    }

    /**
     * Verify DB2 is clean
     */
    private void verifyDb2Clean() {
        try {
            int accountCount = db2QueryUtil.countAccounts();
            if (accountCount > 0) {
                log.warn("DB2 has {} test accounts", accountCount);
                // Optionally auto-clean
                resetDb2();
            } else {
                log.debug("DB2 is clean: ✓");
            }
        } catch (Exception e) {
            log.error("Failed to verify DB2", e);
            throw e;
        }
    }

    /**
     * Count accounts in PostgreSQL
     * Helper method since PostgresQueryUtil may not have this
     */
    private int countPostgresAccounts() {
        try (var conn = postgresQueryUtil.getConnection()) {
            var stmt = conn.createStatement();
            var rs = stmt.executeQuery("SELECT COUNT(*) as COUNT FROM test_schema.accounts");
            if (rs.next()) {
                return rs.getInt("COUNT");
            }
        } catch (Exception e) {
            log.error("Failed to count PostgreSQL accounts", e);
        }
        return 0;
    }

    /**
     * Hook for handling long-running tests
     * Resets if test takes too long
     */
    @After(order = 25)
    public void handleLongRunningTest(Scenario scenario) {
        try {
            Long testStartTime = (Long) Thread.currentThread()
                    .currentThread()
                    .getAttribute("test_start_time");

            if (testStartTime != null) {
                long duration = System.currentTimeMillis() - testStartTime;
                long timeoutMs = 30000; // 30 seconds

                if (duration > timeoutMs) {
                    log.warn("Test took {}ms, exceeding timeout of {}ms", duration, timeoutMs);
                    log.warn("Forcing cleanup");
                    try {
                        resetPostgres();
                        resetDb2();
                    } catch (Exception e) {
                        log.error("Force cleanup failed", e);
                    }
                }
            }
        } catch (Exception e) {
            log.debug("Could not check test duration", e);
        }
    }

    /**
     * Selective reset by target ID
     * Called from steps if needed
     */
    public void resetByTargetId(Integer targetId) {
        log.info("Resetting test data for targetId: {}", targetId);

        try {
            postgresQueryUtil.deleteAccount(targetId);
            log.debug("Deleted from PostgreSQL: {}", targetId);

            db2QueryUtil.deleteAccount(targetId);
            log.debug("Deleted from DB2: {}", targetId);

            log.info("Selective reset completed: ✓");
        } catch (Exception e) {
            log.error("Selective reset failed", e);
            throw e;
        }
    }

    /**
     * Force full truncate (use with caution)
     */
    public void forceFullTruncate() {
        log.warn("FORCE FULL TRUNCATE - This will delete all test data");

        try {
            postgresQueryUtil.truncateTestData();
            log.warn("PostgreSQL forcefully truncated");

            db2QueryUtil.truncateTestData();
            log.warn("DB2 forcefully truncated");

        } catch (Exception e) {
            log.error("Force truncate failed", e);
            throw e;
        }
    }
}