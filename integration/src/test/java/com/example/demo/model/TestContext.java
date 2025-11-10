package com.example.demo.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.HashMap;
import java.util.Map;

/**
 * Thread-safe context to hold test state across Cucumber steps
 * Shared across all steps in a single scenario execution
 */
@Data
@NoArgsConstructor
public class TestContext {

    /**
     * Current test account being processed
     */
    private TestAccountData currentAccount;

    /**
     * Account data retrieved from PostgreSQL
     */
    private TestAccountData postgresAccount;

    /**
     * Account data retrieved from DB2
     */
    private TestAccountData db2Account;

    /**
     * Kafka message payload ready to be sent
     */
    private Map<String, Object> kafkaMessagePayload;

    /**
     * Kafka headers for the message
     */
    private Map<String, String> kafkaHeaders;

    /**
     * Generated TTPID value (after processing)
     */
    private String generatedTtpId;

    /**
     * Stores any error messages encountered during test
     */
    private String errorMessage;

    /**
     * Generic storage for test data
     */
    private Map<String, Object> testData = new HashMap<>();

    /**
     * Check if test completed successfully
     */
    private boolean testPassed = true;

    /**
     * Initialize Kafka headers map
     */
    public void initializeKafkaHeaders() {
        this.kafkaHeaders = new HashMap<>();
    }

    /**
     * Add Kafka header
     */
    public void addKafkaHeader(String key, String value) {
        if (this.kafkaHeaders == null) {
            initializeKafkaHeaders();
        }
        this.kafkaHeaders.put(key, value);
    }

    /**
     * Initialize Kafka message payload map
     */
    public void initializeKafkaPayload() {
        this.kafkaMessagePayload = new HashMap<>();
    }

    /**
     * Add data to test context storage
     */
    public void storeTestData(String key, Object value) {
        this.testData.put(key, value);
    }

    /**
     * Retrieve stored test data
     */
    public Object getTestData(String key) {
        return this.testData.get(key);
    }

    /**
     * Mark test as failed with message
     */
    public void markTestFailed(String message) {
        this.testPassed = false;
        this.errorMessage = message;
    }

    /**
     * Clear all context data (useful for test isolation)
     */
    public void clear() {
        this.currentAccount = null;
        this.postgresAccount = null;
        this.db2Account = null;
        this.kafkaMessagePayload = null;
        this.kafkaHeaders = null;
        this.generatedTtpId = null;
        this.errorMessage = null;
        this.testData.clear();
        this.testPassed = true;
    }

    @Override
    public String toString() {
        return String.format(
                "TestContext{currentAccount=%s, ttpId='%s', testPassed=%b, errorMsg='%s'}",
                currentAccount, generatedTtpId, testPassed, errorMessage
        );
    }
}