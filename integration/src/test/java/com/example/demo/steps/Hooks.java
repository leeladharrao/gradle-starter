package com.example.demo.steps;

import com.example.demo.builder.TestDataBuilder;
import com.example.demo.client.DB2Client;
import com.example.demo.client.KafkaProducer;
import com.example.demo.client.PostgresClient;
import com.example.demo.config.ConfigProvider;
import com.example.demo.constants.ApplicationConstants;
import com.example.demo.constants.DatabaseConstants;
import com.example.demo.context.TestContext;
import io.cucumber.java.Before;
import io.cucumber.java.After;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Cucumber hooks for test setup and teardown
 * Runs before and after each scenario
 * 
 * Note: Picocontainer will inject TestContext automatically if it's registered
 * For now, we use getInstance() pattern for singleton clients
 */
public class Hooks {
    private static final Logger logger = LoggerFactory.getLogger(Hooks.class);
    private final TestContext context;
    private final PostgresClient postgresClient;
    private final DB2Client db2Client;
    private final KafkaProducer kafkaProducer;
    private final ConfigProvider config;

    /**
     * Constructor for dependency injection via Picocontainer
     * Picocontainer will create TestContext and inject it here
     */
    public Hooks(TestContext context) {
        this.context = context;
        this.postgresClient = PostgresClient.getInstance();
        this.db2Client = DB2Client.getInstance();
        this.kafkaProducer = KafkaProducer.getInstance();
        this.config = ConfigProvider.getInstance();
    }

    /**
     * Before each scenario: Setup test environment
     */
    @Before
    public void beforeScenario() {
        logger.info("========== BEFORE SCENARIO ==========");

        // Clear test context
        context.clear();
        logger.debug("Test context cleared");

        // Reset test data builder
        TestDataBuilder.reset();
        logger.debug("Test data builder reset");

        // Verify database connections
        try {
            verifyDatabaseConnections();
            logger.info("Database connections verified");
        } catch (Exception e) {
            logger.error("Database connection verification failed", e);
            throw new RuntimeException("Failed to verify database connections", e);
        }

        // Verify Kafka connection
        try {
            verifyKafkaConnection();
            logger.info("Kafka connection verified");
        } catch (Exception e) {
            logger.error("Kafka connection verification failed", e);
            throw new RuntimeException("Failed to verify Kafka connection", e);
        }

        logger.info("Test setup complete");
    }

    /**
     * After each scenario: Cleanup test data
     */
    @After
    public void afterScenario() {
        logger.info("========== AFTER SCENARIO ==========");

        if (!config.isCleanupEnabled()) {
            logger.info("Cleanup disabled, skipping data cleanup");
            return;
        }

        try {
            cleanupTestData();
            logger.info("Test data cleanup complete");
        } catch (Exception e) {
            logger.error("Error during test cleanup", e);
            // Continue cleanup even if one fails
        }

        // Clear context
        context.clear();
        logger.debug("Test context cleared after scenario");
    }

    /**
     * Verify database connections
     */
    private void verifyDatabaseConnections() {
        try {
            // Test PostgreSQL connection
            postgresClient.executeQuery(DatabaseConstants.QUERY_POSTGRES_TEST);
            logger.debug("PostgreSQL connection verified");

            // Test DB2 connection
            db2Client.executeQuery(DatabaseConstants.QUERY_DB2_TEST);
            logger.debug("DB2 connection verified");

        } catch (Exception e) {
            logger.error(ApplicationConstants.ERROR_DATABASE_CONNECTION_FAILED, e);
            throw new RuntimeException(ApplicationConstants.ERROR_DATABASE_CONNECTION_FAILED, e);
        }
    }

    /**
     * Verify Kafka connection
     */
    private void verifyKafkaConnection() {
        // Kafka producer is lazily initialized on first send
        // Just verify configuration is available
        String bootstrapServers = config.getKafkaBootstrapServers();
        String topic = config.getKafkaTopicUserSyncEvents();

        if (bootstrapServers == null || bootstrapServers.isEmpty()) {
            throw new RuntimeException("Kafka bootstrap servers not configured");
        }

        if (topic == null || topic.isEmpty()) {
            throw new RuntimeException("Kafka topic not configured");
        }

        logger.debug("Kafka configuration verified - Servers: {}, Topic: {}",
                bootstrapServers, topic);
    }

    /**
     * Cleanup test data after scenario
     */
    private void cleanupTestData() {
        String testPrefix = config.getTestDataPrefix();

        logger.info("Cleaning up test data with prefix: {}", testPrefix);

        try {
            // Cleanup from DB2
            db2Client.deleteTestData(testPrefix);
            logger.debug("Test data cleaned from DB2");
        } catch (Exception e) {
            logger.warn("Failed to cleanup DB2 test data", e);
        }

        try {
            // Cleanup from PostgreSQL
            postgresClient.deleteTestData(DatabaseConstants.TABLE_USERS, DatabaseConstants.COL_USER_ID, testPrefix);
            postgresClient.deleteTestData(DatabaseConstants.TABLE_ACCOUNT_SEGMENTS, DatabaseConstants.COL_ACCOUNT_ID, testPrefix);
            logger.debug("Test data cleaned from PostgreSQL");
        } catch (Exception e) {
            logger.warn("Failed to cleanup PostgreSQL test data", e);
        }
    }

    /**
     * Alternative hooks for specific tags
     * Example: Run only for scenarios tagged with @database
     */
    @Before("@database")
    public void beforeDatabaseScenario() {
        logger.info("Setting up for database test");
        // Additional setup for database-specific tests
    }

    /**
     * Hook for Kafka-specific scenarios
     */
    @Before("@kafka")
    public void beforeKafkaScenario() {
        logger.info("Setting up for Kafka test");
        // Additional setup for Kafka-specific tests
    }

    /**
     * Cleanup hook for Kafka scenarios
     */
    @After("@kafka")
    public void afterKafkaScenario() {
        logger.info("Cleaning up after Kafka test");
        try {
            kafkaProducer.flush();
            logger.debug("Kafka producer flushed");
        } catch (Exception e) {
            logger.warn("Failed to flush Kafka producer", e);
        }
    }
}