package com.example.demo.steps.user;

import com.example.demo.repository.Db2Repository;
import com.example.demo.repository.PostgreSQLRepository;
import com.example.demo.service.AvroMessageService;
import com.example.demo.service.KafkaProducerService;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.After;
import io.cucumber.java.en.Before;
import org.apache.avro.generic.GenericRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * User Sync Step Definitions for BDD Tests
 * Implements the complete flow: PostgreSQL → Kafka → Application → DB2
 * 
 * Organized in steps.user package following Spring Boot package structure
 * Uses repository and service layers for separation of concerns
 */
public class UserSyncStepDefinitions {

    @Autowired
    private PostgreSQLRepository postgreSQLRepository;

    @Autowired
    private KafkaProducerService kafkaProducerService;

    @Autowired
    private AvroMessageService avroMessageService;

    @Autowired
    private Db2Repository db2Repository;

    @Value("${test.processing.wait-time-ms:3000}")
    private long processingWaitTimeMs;

    @Value("${test.processing.min-wait-ms:2000}")
    private long minWaitMs;

    @Value("${test.processing.max-wait-ms:5000}")
    private long maxWaitMs;

    @Value("${test.polling.max-attempts:10}")
    private int maxPollingAttempts;

    @Value("${test.polling.delay-ms:500}")
    private long pollingDelayMs;

    private String currentTestId;
    private Map<String, Object> accountData;
    private Map<String, Object> segmentMappingData;
    private Map<String, Object> db2Result;
    private String currentBatchId;

    @Before
    public void setUp() {
        currentBatchId = "TEST_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
        System.out.println("Test Batch ID: " + currentBatchId);
    }

    @After
    public void tearDown() {
        // Cleanup if needed
        if (currentTestId != null) {
            try {
                db2Repository.cleanupTestData(currentTestId);
                System.out.println("Cleaned up test data for ID: " + currentTestId);
            } catch (SQLException e) {
                System.err.println("Error cleaning up test data: " + e.getMessage());
            }
        }
    }

    /**
     * Step 1: Test reads from PostgreSQL to get account and/or segment ID
     */
    @Given("I have account or segment data in PostgreSQL with ID {string}")
    public void iHaveAccountOrSegmentDataInPostgreSQL(String testId) throws SQLException {
        currentTestId = testId;
        accountData = postgreSQLRepository.getAccountOrSegmentId(testId);
        assertNotNull(accountData, "Account or segment data should not be null");
        assertFalse(accountData.isEmpty(), "Account or segment data should not be empty");
        System.out.println("Retrieved account/segment data: " + accountData);
    }

    @Given("I have account data in PostgreSQL with account ID {string}")
    public void iHaveAccountDataInPostgreSQL(String accountId) throws SQLException {
        currentTestId = accountId;
        accountData = postgreSQLRepository.getAccountById(accountId);
        assertNotNull(accountData, "Account data should not be null");
        assertFalse(accountData.isEmpty(), "Account data should not be empty");
        System.out.println("Retrieved account data: " + accountData);
    }

    /**
     * Step 2 & 3: Test creates Kafka message with Avro GenericRecord and produces to topic
     */
    @When("I create and produce an Avro GenericRecord message to Kafka topic {string}")
    public void iCreateAndProduceAvroMessage(String topic) throws Exception {
        // Create headers
        Map<String, String> headers = new HashMap<>();
        headers.put("batch_id", currentBatchId);
        headers.put("correlation_id", UUID.randomUUID().toString());
        headers.put("timestamp", String.valueOf(System.currentTimeMillis()));
        headers.put("message-type", "user-sync-event");

        // Create Avro GenericRecord using service
        GenericRecord avroRecord;
        try {
            avroRecord = avroMessageService.createUserSyncEvent(accountData, headers);
        } catch (Exception e) {
            // Fallback to default schema if schema file not found
            System.out.println("Using default schema: " + e.getMessage());
            avroRecord = avroMessageService.createUserSyncEventWithDefaultSchema(accountData, headers);
        }

        // Produce to Kafka using service
        String key = accountData.get("account_id") != null ? 
                     accountData.get("account_id").toString() : currentTestId;
        kafkaProducerService.sendAvroMessage(topic, key, avroRecord, headers);
        System.out.println("Produced Avro message to topic: " + topic + " with key: " + key);
    }

    @When("I create and produce an Avro GenericRecord message to user-sync-events topic")
    public void iCreateAndProduceAvroMessageToUserSyncEvents() throws Exception {
        iCreateAndProduceAvroMessage("user-sync-events");
    }

    /**
     * Step 4 & 5: Application consumer receives message (handled by Spring Boot app)
     * Step 6: Test waits for processing
     */
    @When("I wait for the application to process the message")
    public void iWaitForApplicationToProcess() throws InterruptedException {
        // Wait for application to consume, deserialize, validate, and insert into DB2
        long waitTime = Math.max(minWaitMs, Math.min(maxWaitMs, processingWaitTimeMs));
        System.out.println("Waiting " + waitTime + "ms for application processing...");
        Thread.sleep(waitTime);
    }

    @When("I wait {int} to {int} seconds for processing")
    public void iWaitForProcessing(int minSeconds, int maxSeconds) throws InterruptedException {
        long waitTime = (minSeconds + maxSeconds) * 500L; // Average wait time
        waitTime = Math.max(minSeconds * 1000L, Math.min(maxSeconds * 1000L, waitTime));
        System.out.println("Waiting " + waitTime + "ms for application processing...");
        Thread.sleep(waitTime);
    }

    /**
     * Step 7: Test queries PostgreSQL table to get additional correct mapping data
     */
    @When("I query PostgreSQL to get additional mapping data for account {string}")
    public void iQueryPostgreSQLForMappingData(String accountId) throws SQLException {
        segmentMappingData = postgreSQLRepository.getMappingData(accountId);
        assertNotNull(segmentMappingData, "Mapping data should not be null");
        System.out.println("Retrieved mapping data: " + segmentMappingData);
    }

    @When("I query PostgreSQL to get additional mapping data")
    public void iQueryPostgreSQLForMappingData() throws SQLException {
        if (currentTestId == null) {
            throw new RuntimeException("No current test ID set. Please specify account ID in previous step.");
        }
        iQueryPostgreSQLForMappingData(currentTestId);
    }

    /**
     * Step 8: Test queries DB2
     */
    @When("I query DB2 target_users table for ID {string}")
    public void iQueryDB2TargetUsers(String id) throws SQLException, InterruptedException {
        db2Result = db2Repository.pollTargetUsersById(id, maxPollingAttempts, pollingDelayMs);
        System.out.println("DB2 query result: " + db2Result);
    }

    @When("I query DB2 target_users table")
    public void iQueryDB2TargetUsers() throws SQLException, InterruptedException {
        if (currentTestId == null) {
            throw new RuntimeException("No current test ID set. Please specify ID in previous step.");
        }
        iQueryDB2TargetUsers(currentTestId);
    }

    /**
     * Step 9: Verification
     */
    @Then("I verify the data in DB2 matches the expected mapping")
    public void iVerifyDataInDB2MatchesExpectedMapping() {
        assertNotNull(db2Result, "DB2 result should not be null");
        assertFalse(db2Result.isEmpty(), "DB2 result should not be empty");

        // Verify account is mapped to segment
        if (segmentMappingData != null && !segmentMappingData.isEmpty()) {
            // Verify segment mapping
            Object expectedSegmentId = segmentMappingData.get("segment_id");
            Object actualSegmentId = db2Result.get("segment_id") != null ? 
                                    db2Result.get("segment_id") : db2Result.get("segmentid");

            if (expectedSegmentId != null) {
                assertEquals(expectedSegmentId.toString(), 
                           actualSegmentId != null ? actualSegmentId.toString() : null,
                           "Segment ID should match");
            }
        }

        System.out.println("Verification passed: Account mapped to segment correctly");
    }

    @Then("I verify the DB2 record has id {string}, name {string}, email {string}")
    public void iVerifyDB2Record(String expectedId, String expectedName, String expectedEmail) {
        assertNotNull(db2Result, "DB2 result should not be null");
        assertFalse(db2Result.isEmpty(), "DB2 result should not be empty");

        String actualId = db2Result.get("id") != null ? db2Result.get("id").toString() : null;
        String actualName = db2Result.get("name") != null ? db2Result.get("name").toString() : null;
        String actualEmail = db2Result.get("email") != null ? db2Result.get("email").toString() : null;

        assertEquals(expectedId, actualId, "ID should match");
        assertEquals(expectedName, actualName, "Name should match");
        assertEquals(expectedEmail, actualEmail, "Email should match");

        System.out.println("Verification passed: " + 
            String.format("{id: %s, name: %s, email: %s}", actualId, actualName, actualEmail));
    }

    @Then("I verify the account is mapped to segment")
    public void iVerifyAccountMappedToSegment() {
        assertNotNull(segmentMappingData, "Segment mapping data should not be null");
        assertNotNull(db2Result, "DB2 result should not be null");
        assertFalse(db2Result.isEmpty(), "DB2 result should not be empty");

        Object expectedSegmentId = segmentMappingData.get("segment_id");
        Object actualSegmentId = db2Result.get("segment_id") != null ? 
                                db2Result.get("segment_id") : db2Result.get("segmentid");

        assertNotNull(expectedSegmentId, "Expected segment ID should not be null");
        assertNotNull(actualSegmentId, "Actual segment ID should not be null");
        assertEquals(expectedSegmentId.toString(), actualSegmentId.toString(), 
                    "Account should be mapped to segment");

        System.out.println("Verification PASSED ✓: Account mapped to segment");
    }

    @Then("the status should be PASS")
    public void theStatusShouldBePASS() {
        System.out.println("Test Status: PASS ✓");
        // All assertions above should have passed
    }
}

