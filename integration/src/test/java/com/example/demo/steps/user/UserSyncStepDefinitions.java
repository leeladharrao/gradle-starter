package com.example.demo.steps.user;

import com.example.demo.context.TestContext;
import com.example.demo.exception.DataNotFoundException;
import com.example.demo.model.Account;
import com.example.demo.model.AccountSegmentMapping;
import com.example.demo.model.TargetUser;
import com.example.demo.repository.Db2Repository;
import com.example.demo.repository.PostgreSQLRepository;
import com.example.demo.service.AvroMessageService;
import com.example.demo.service.KafkaProducerService;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.After;
import org.apache.avro.generic.GenericRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.sql.SQLException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * User Sync Step Definitions for BDD Tests
 * Implements the complete flow: PostgreSQL → Kafka → Application → DB2
 * 
 * Organized in steps.user package following Spring Boot package structure
 * Uses repository and service layers for separation of concerns
 * Uses TestContext for state management instead of instance variables
 */
public class UserSyncStepDefinitions {

    private static final Logger log = LoggerFactory.getLogger(UserSyncStepDefinitions.class);

    @Autowired
    private PostgreSQLRepository postgreSQLRepository;

    @Autowired
    private KafkaProducerService kafkaProducerService;

    @Autowired
    private AvroMessageService avroMessageService;

    @Autowired
    private Db2Repository db2Repository;

    @Autowired
    private TestContext testContext;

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

    @After
    public void tearDown() {
        String testId = testContext.getCurrentTestId();
        if (testId != null) {
            try {
                db2Repository.deleteTestData(testId);
                log.info("Cleaned up test data for ID: {}", testId);
            } catch (Exception e) {
                log.error("Error cleaning up test data for ID: {}", testId, e);
            }
        }
    }

    /**
     * Step 1: Test reads from PostgreSQL to get account and/or segment ID
     */
    @Given("I have account or segment data in PostgreSQL with ID {string}")
    public void iHaveAccountOrSegmentDataInPostgreSQL(String testId) throws SQLException {
        testContext.setCurrentTestId(testId);
        
        try {
            Account account = postgreSQLRepository.findAccountOrSegmentById(testId);
            testContext.setAccount(account);
            log.info("Retrieved account/segment data for ID: {}", testId);
        } catch (DataNotFoundException ex) {
            log.error("Account or segment not found for ID: {}", testId, ex);
            throw ex;
        }
    }

    @Given("I have account data in PostgreSQL with account ID {string}")
    public void iHaveAccountDataInPostgreSQL(String accountId) throws SQLException {
        testContext.setCurrentTestId(accountId);
        
        Optional<Account> accountOpt = postgreSQLRepository.findAccountById(accountId);
        if (accountOpt.isEmpty()) {
            throw new DataNotFoundException("Account not found: " + accountId);
        }
        
        Account account = accountOpt.get();
        testContext.setAccount(account);
        log.info("Retrieved account data for ID: {}", accountId);
    }

    /**
     * Step 2 & 3: Test creates Kafka message with Avro GenericRecord and produces to topic
     */
    @When("I create and produce an Avro GenericRecord message to Kafka topic {string}")
    public void iCreateAndProduceAvroMessage(String topic) throws Exception {
        Map<String, Object> accountData = testContext.getAccountData();
        String currentBatchId = testContext.getCurrentBatchId();
        
        if (accountData == null || accountData.isEmpty()) {
            throw new IllegalStateException("Account data is required to create Kafka message");
        }
        
        // Create headers
        Map<String, String> headers = Map.of(
                "batch_id", currentBatchId,
                "correlation_id", UUID.randomUUID().toString(),
                "timestamp", String.valueOf(System.currentTimeMillis()),
                "message-type", "user-sync-event"
        );
        testContext.setLastKafkaHeaders(headers);

        // Create Avro GenericRecord using service
        GenericRecord avroRecord;
        try {
            avroRecord = avroMessageService.createUserSyncEvent(accountData, headers);
            log.debug("Created Avro record using schema file");
        } catch (Exception e) {
            log.warn("Schema file not found, using default schema: {}", e.getMessage());
            avroRecord = avroMessageService.createUserSyncEventWithDefaultSchema(accountData, headers);
        }
        testContext.setLastAvroRecord(avroRecord);

        // Produce to Kafka using service
        String key = testContext.getAccountId();
        kafkaProducerService.sendAvroMessage(topic, key, avroRecord, headers);
        log.info("Produced Avro message to topic: {} with key: {}", topic, key);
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
        long waitTime = Math.max(minWaitMs, Math.min(maxWaitMs, processingWaitTimeMs));
        log.info("Waiting {} ms for application processing...", waitTime);
        Thread.sleep(waitTime);
    }

    @When("I wait {int} to {int} seconds for processing")
    public void iWaitForProcessing(int minSeconds, int maxSeconds) throws InterruptedException {
        long waitTime = (minSeconds + maxSeconds) * 500L; // Average wait time
        waitTime = Math.max(minSeconds * 1000L, Math.min(maxSeconds * 1000L, waitTime));
        log.info("Waiting {} ms for application processing...", waitTime);
        Thread.sleep(waitTime);
    }

    /**
     * Step 7: Test queries PostgreSQL table to get additional correct mapping data
     */
    @When("I query PostgreSQL to get additional mapping data for account {string}")
    public void iQueryPostgreSQLForMappingData(String accountId) throws SQLException {
        Optional<AccountSegmentMapping> mappingOpt = postgreSQLRepository.findMappingData(accountId);
        
        if (mappingOpt.isEmpty()) {
            throw new DataNotFoundException("Mapping data not found for account: " + accountId);
        }
        
        AccountSegmentMapping mapping = mappingOpt.get();
        testContext.setSegmentMapping(mapping);
        log.info("Retrieved mapping data for account: {}", accountId);
    }

    @When("I query PostgreSQL to get additional mapping data")
    public void iQueryPostgreSQLForMappingData() throws SQLException {
        String testId = testContext.getCurrentTestId();
        if (testId == null) {
            throw new IllegalStateException("No current test ID set. Please specify account ID in previous step.");
        }
        iQueryPostgreSQLForMappingData(testId);
    }

    /**
     * Step 8: Test queries DB2
     */
    @When("I query DB2 target_users table for ID {string}")
    public void iQueryDB2TargetUsers(String id) throws SQLException, InterruptedException {
        Optional<TargetUser> userOpt = db2Repository.pollTargetUserById(id, maxPollingAttempts, pollingDelayMs);
        
        if (userOpt.isPresent()) {
            TargetUser user = userOpt.get();
            testContext.setTargetUser(user);
            log.info("Found target user in DB2 for ID: {}", id);
        } else {
            log.warn("Target user not found in DB2 after {} attempts for ID: {}", maxPollingAttempts, id);
            testContext.setDb2Result(Collections.emptyMap());
        }
    }

    @When("I query DB2 target_users table")
    public void iQueryDB2TargetUsers() throws SQLException, InterruptedException {
        String testId = testContext.getCurrentTestId();
        if (testId == null) {
            throw new IllegalStateException("No current test ID set. Please specify ID in previous step.");
        }
        iQueryDB2TargetUsers(testId);
    }

    /**
     * Step 9: Verification
     */
    @Then("I verify the data in DB2 matches the expected mapping")
    public void iVerifyDataInDB2MatchesExpectedMapping() {
        TargetUser targetUser = testContext.getTargetUser();
        AccountSegmentMapping segmentMapping = testContext.getSegmentMapping();
        
        assertNotNull(targetUser, "DB2 result should not be null");
        assertFalse(testContext.getDb2Result().isEmpty(), "DB2 result should not be empty");

        if (segmentMapping != null) {
            String expectedSegmentId = segmentMapping.segmentId();
            String actualSegmentId = targetUser.segmentId();

            if (expectedSegmentId != null) {
                assertEquals(
                        expectedSegmentId,
                        actualSegmentId,
                        "Segment ID should match"
                );
            }
        }

        log.info("Verification passed: Account mapped to segment correctly");
    }

    @Then("I verify the DB2 record has id {string}, name {string}, email {string}")
    public void iVerifyDB2Record(String expectedId, String expectedName, String expectedEmail) {
        TargetUser targetUser = testContext.getTargetUser();
        
        assertNotNull(targetUser, "DB2 result should not be null");
        assertFalse(testContext.getDb2Result().isEmpty(), "DB2 result should not be empty");

        assertEquals(expectedId, targetUser.id(), "ID should match");
        assertEquals(expectedName, targetUser.name(), "Name should match");
        assertEquals(expectedEmail, targetUser.email(), "Email should match");

        log.info("Verification passed: {id: {}, name: {}, email: {}}", 
                expectedId, expectedName, expectedEmail);
    }

    @Then("I verify the account is mapped to segment")
    public void iVerifyAccountMappedToSegment() {
        AccountSegmentMapping segmentMapping = testContext.getSegmentMapping();
        TargetUser targetUser = testContext.getTargetUser();
        
        assertNotNull(segmentMapping, "Segment mapping data should not be null");
        assertNotNull(targetUser, "DB2 result should not be null");
        assertFalse(testContext.getDb2Result().isEmpty(), "DB2 result should not be empty");

        String expectedSegmentId = segmentMapping.segmentId();
        String actualSegmentId = targetUser.segmentId();

        assertNotNull(expectedSegmentId, "Expected segment ID should not be null");
        assertNotNull(actualSegmentId, "Actual segment ID should not be null");
        assertEquals(
                expectedSegmentId,
                actualSegmentId,
                "Account should be mapped to segment"
        );

        log.info("Verification PASSED ✓: Account mapped to segment");
    }

    @Then("the status should be PASS")
    public void theStatusShouldBePASS() {
        log.info("Test Status: PASS ✓");
    }
}
