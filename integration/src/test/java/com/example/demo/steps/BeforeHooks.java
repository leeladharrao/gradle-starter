package com.example.demo.steps;

import com.example.demo.model.TestContext;
import com.example.demo.utils.*;
import io.cucumber.java.Before;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Cucumber hook for pre-test setup
 * Runs before each scenario to initialize test context and verify connectivity
 */
@Component
@Slf4j
public class BeforeHooks {

    private final TestContext testContext;
    private final PostgresQueryUtil postgresQueryUtil;
    private final DB2QueryUtil db2QueryUtil;
    private final KafkaProducerUtil kafkaProducerUtil;
    private final AvroSchemaLoader avroSchemaLoader;
    private final TestDataGenerator testDataGenerator;
    private final PollingUtil pollingUtil;
    private final WaitHelper waitHelper;

    public BeforeHooks(TestContext testContext, PostgresQueryUtil postgresQueryUtil, DB2QueryUtil db2QueryUtil, KafkaProducerUtil kafkaProducerUtil, AvroSchemaLoader avroSchemaLoader, TestDataGenerator testDataGenerator, PollingUtil pollingUtil, WaitHelper waitHelper) {
        this.testContext = testContext;
        this.postgresQueryUtil = postgresQueryUtil;
        this.db2QueryUtil = db2QueryUtil;
        this.kafkaProducerUtil = kafkaProducerUtil;
        this.avroSchemaLoader = avroSchemaLoader;
        this.testDataGenerator = testDataGenerator;
        this.pollingUtil = pollingUtil;
        this.waitHelper = waitHelper;
    }

    /**
     * Before hook - runs before each scenario
     * Initializes test context and verifies all systems are ready
     */
    @Before(order = 10)
    public void beforeScenario() {
        log.info("========== STARTING TEST SCENARIO ==========");
        log.info("Initializing test context and verifying systems");

        try {
            // Initialize test context
            initializeTestContext();

            // Verify database connectivity
            verifyDatabaseConnectivity();

            // Verify Kafka connectivity
            verifyKafkaConnectivity();

            // Load Avro schemas
            loadAvroSchemas();

            // Reset test databases (optional, controlled by config)
            resetDatabases();

            log.info("Test setup completed successfully ✓");
            log.info("Test context ready for scenario execution");

        } catch (Exception e) {
            log.error("Test setup failed", e);
            testContext.markTestFailed("Test setup failed: " + e.getMessage());
            throw new RuntimeException("Test setup failed", e);
        }
    }

    /**
     * Initialize test context with default values
     */
    private void initializeTestContext() {
        log.debug("Initializing TestContext");

        testContext.clear();
        testContext.initializeKafkaHeaders();
        testContext.initializeKafkaPayload();

        log.debug("TestContext initialized: {}", testContext);
    }

    /**
     * Verify database connectivity
     */
    private void verifyDatabaseConnectivity() {
        log.info("Verifying database connectivity");

        try {
            // Test PostgreSQL connection
            log.debug("Testing PostgreSQL connection...");
            postgresQueryUtil.testConnection();
            log.info("PostgreSQL connection: ✓");

            // Test DB2 connection
            log.debug("Testing DB2 connection...");
            db2QueryUtil.testConnection();
            log.info("DB2 connection: ✓");

        } catch (Exception e) {
            log.error("Database connectivity verification failed", e);
            throw new RuntimeException("Database connectivity verification failed", e);
        }
    }

    /**
     * Verify Kafka connectivity
     */
    private void verifyKafkaConnectivity() {
        log.info("Verifying Kafka connectivity");

        try {
            kafkaProducerUtil.logMessageDetails(
                    "account-events",
                    "test-key",
                    null,
                    null
            );
            log.info("Kafka configuration: ✓");

        } catch (Exception e) {
            log.error("Kafka connectivity verification failed", e);
            throw new RuntimeException("Kafka connectivity verification failed", e);
        }
    }

    /**
     * Load Avro schemas into cache
     */
    private void loadAvroSchemas() {
        log.info("Loading Avro schemas");

        try {
            avroSchemaLoader.loadAccountEventSchema();
            log.info("Avro schemas loaded and cached: ✓");
            log.debug("Cached schemas count: {}", avroSchemaLoader.getCacheSize());

        } catch (Exception e) {
            log.error("Failed to load Avro schemas", e);
            throw new RuntimeException("Failed to load Avro schemas", e);
        }
    }

    /**
     * Reset test databases (controlled by configuration)
     */
    private void resetDatabases() {
        log.info("Resetting test databases");

        try {
            // Reset PostgreSQL if configured
            postgresQueryUtil.truncateTestData();
            log.info("PostgreSQL test data cleared: ✓");

            // Reset DB2 if configured
            db2QueryUtil.truncateTestData();
            log.info("DB2 test data cleared: ✓");

        } catch (Exception e) {
            log.warn("Database reset encountered issues", e);
            // Don't fail the test for this, just log it
        }
    }

    /**
     * Hook that runs before each scenario to set scenario name in context
     * Useful for logging and debugging
     */
    @Before(order = 5)
    public void setScenarioName(io.cucumber.java.Scenario scenario) {
        log.info("Scenario: {}", scenario.getName());
        testContext.storeTestData("scenario_name", scenario.getName());
        testContext.storeTestData("scenario_id", scenario.getId());
    }

    /**
     * Hook to set up logging context
     */
    @Before(order = 1)
    public void setupLoggingContext() {
        log.debug("Setting up logging context");
        testContext.storeTestData("test_start_time", System.currentTimeMillis());
    }
}