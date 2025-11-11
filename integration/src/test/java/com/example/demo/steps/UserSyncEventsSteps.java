package com.example.demo.steps;

import com.example.demo.db.DatabaseReader;
import com.example.demo.kafka.KafkaAvroPublisher;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.And;

import java.sql.SQLException;
import java.util.*;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Step definitions for user-sync-events BDD test scenarios.
 * This class implements the Cucumber step definitions for testing account to segment mapping.
 */
public class UserSyncEventsSteps {
    private static final Logger logger = Logger.getLogger(UserSyncEventsSteps.class.getName());
    
    private DatabaseReader databaseReader;
    private KafkaAvroPublisher kafkaPublisher;
    
    // Test context to store data between steps
    private Map<String, Object> testContext = new HashMap<>();
    
    @Before
    public void beforeScenario(Scenario scenario) {
        logger.info("Starting scenario: " + scenario.getName());
        testContext.clear();
    }
    
    @After
    public void afterScenario(Scenario scenario) {
        logger.info("Finishing scenario: " + scenario.getName() + " - Status: " + scenario.getStatus());
        cleanup();
    }
    
    @Given("the test environment is configured")
    public void the_test_environment_is_configured() {
        logger.info("Setting up test environment");
        databaseReader = new DatabaseReader();
        kafkaPublisher = new KafkaAvroPublisher();
        testContext.clear();
        logger.info("Test environment configured successfully");
    }
    
    @Given("I read account and segment ID from PostgreSQL")
    public void i_read_account_and_segment_id_from_postgresql() throws SQLException {
        logger.info("Reading account and segment ID from PostgreSQL");
        Map<String, Object> accountSegment = databaseReader.getAccountAndSegment();
        
        assertNotNull(accountSegment, "Account and segment should be found in PostgreSQL");
        assertTrue(accountSegment.containsKey("account_id"), "Account ID should be present");
        assertTrue(accountSegment.containsKey("segment_id"), "Segment ID should be present");
        
        Object accountId = accountSegment.get("account_id");
        Object segmentId = accountSegment.get("segment_id");
        
        testContext.put("account_id", accountId);
        testContext.put("segment_id", segmentId);
        
        logger.info("Retrieved account_id: " + accountId + ", segment_id: " + segmentId);
    }
    
    @And("I query PostgreSQL for mapping data for account {string}")
    public void i_query_postgresql_for_mapping_data_for_account(String accountIdPlaceholder) throws SQLException {
        // Get account ID from context (set in previous step)
        Object accountId = testContext.get("account_id");
        assertNotNull(accountId, "Account ID should be available in test context");
        
        // Use account ID from context regardless of placeholder
        String accountIdStr = accountId.toString();
        
        logger.info("Querying PostgreSQL for mapping data for account: " + accountIdStr);
        List<Map<String, Object>> mappingData = databaseReader.getMappingData(accountIdStr);
        
        if (mappingData != null && !mappingData.isEmpty()) {
            testContext.put("mapping_data", mappingData.get(0));
            logger.info("Retrieved mapping data: " + mappingData.get(0));
        } else {
            logger.warning("No mapping data found for account: " + accountIdStr);
            testContext.put("mapping_data", null);
        }
    }
    
    @When("I publish a Kafka Avro message to topic {string} with account data and headers")
    public void i_publish_a_kafka_avro_message_to_topic_with_account_data_and_headers(String topic) {
        Object accountId = testContext.get("account_id");
        Object segmentId = testContext.get("segment_id");
        @SuppressWarnings("unchecked")
        Map<String, Object> mappingData = (Map<String, Object>) testContext.get("mapping_data");
        
        assertNotNull(accountId, "Account ID should be available");
        assertNotNull(segmentId, "Segment ID should be available");
        
        logger.info("Publishing Kafka Avro message to topic: " + topic + 
                   " with account_id: " + accountId + ", segment_id: " + segmentId);
        
        kafkaPublisher.publishUserSyncEvent(accountId, segmentId, mappingData);
        
        testContext.put("message_published", true);
        testContext.put("published_topic", topic);
        logger.info("Kafka message published successfully");
    }
    
    @And("I wait for the message to be processed")
    public void i_wait_for_the_message_to_be_processed() {
        logger.info("Waiting for message to be processed");
        try {
            // Wait a bit for the message to be processed by the application
            Thread.sleep(2000); // 2 seconds initial wait
            logger.info("Waiting period completed");
        } catch (InterruptedException e) {
            logger.warning("Wait interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }
    
    @Then("I verify in DB2 that account is mapped to segment")
    public void i_verify_in_db2_that_account_is_mapped_to_segment(io.cucumber.datatable.DataTable dataTable) throws SQLException {
        Map<String, String> expectedData = dataTable.asMap(String.class, String.class);
        String userId = expectedData.get("user_id");
        
        // Get expected values from test context (set in previous steps)
        Object expectedAccountId = testContext.get("account_id");
        Object expectedSegmentId = testContext.get("segment_id");
        
        assertNotNull(expectedAccountId, "Expected account ID should be available in test context");
        assertNotNull(expectedSegmentId, "Expected segment ID should be available in test context");
        
        logger.info("Verifying in DB2 that account " + expectedAccountId + 
                   " is mapped to segment " + expectedSegmentId + " for user " + userId);
        
        // Query DB2 for the target user
        List<Map<String, Object>> targetUsers = databaseReader.getTargetUser(userId);
        
        assertNotNull(targetUsers, "DB2 query should return results");
        assertFalse(targetUsers.isEmpty(), "Target user should be found in DB2 for user_id: " + userId);
        
        Map<String, Object> targetUser = targetUsers.get(0);
        logger.info("Retrieved target user from DB2: " + targetUser);
        
        // Verify account mapping
        Object db2AccountId = targetUser.get("account_id");
        Object db2SegmentId = targetUser.get("segment_id");
        
        // Compare account ID (handle different types by converting to string)
        String expectedAccountIdStr = expectedAccountId.toString();
        String actualAccountIdStr = db2AccountId != null ? db2AccountId.toString() : null;
        
        assertEquals(expectedAccountIdStr, actualAccountIdStr, 
                    "Account ID should match. Expected: " + expectedAccountIdStr + ", Actual: " + actualAccountIdStr);
        
        // Compare segment ID (handle different types by converting to string)
        String expectedSegmentIdStr = expectedSegmentId.toString();
        String actualSegmentIdStr = db2SegmentId != null ? db2SegmentId.toString() : null;
        
        assertEquals(expectedSegmentIdStr, actualSegmentIdStr, 
                    "Segment ID should match. Expected: " + expectedSegmentIdStr + ", Actual: " + actualSegmentIdStr);
        
        logger.info("Verification passed: Account " + expectedAccountIdStr + 
                   " is correctly mapped to segment " + expectedSegmentIdStr);
    }
    
    /**
     * Cleanup method to close resources
     */
    private void cleanup() {
        try {
            if (kafkaPublisher != null) {
                kafkaPublisher.close();
                kafkaPublisher = null;
            }
        } catch (Exception e) {
            logger.warning("Error closing Kafka publisher: " + e.getMessage());
        }
        
        try {
            if (databaseReader != null) {
                databaseReader.closeConnections();
                databaseReader = null;
            }
        } catch (Exception e) {
            logger.warning("Error closing database connections: " + e.getMessage());
        }
        
        testContext.clear();
    }
}

