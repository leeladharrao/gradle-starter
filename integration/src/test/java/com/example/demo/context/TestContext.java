package com.example.demo.context;

import com.example.demo.model.Account;
import com.example.demo.model.AccountSegmentMapping;
import com.example.demo.model.TargetUser;
import org.apache.avro.generic.GenericRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Test Context Component
 * Manages test state and data sharing between step definitions
 * Scoped to cucumber-glue to ensure one instance per scenario
 * 
 * This follows Spring Boot best practices by separating state management
 * from step definitions, making them more testable and reusable
 */
@Component
@Scope("cucumber-glue")
public class TestContext {
    
    private static final Logger log = LoggerFactory.getLogger(TestContext.class);
    
    // Test identifiers
    private String currentTestId;
    private String currentBatchId;
    
    // Data storage (using domain models)
    private Account account;
    private AccountSegmentMapping segmentMapping;
    private TargetUser targetUser;
    
    // Legacy Map-based storage (for backward compatibility during migration)
    private Map<String, Object> accountData;
    private Map<String, Object> segmentMappingData;
    private Map<String, Object> db2Result;
    
    // Kafka/Avro related
    private GenericRecord lastAvroRecord;
    private Map<String, String> lastKafkaHeaders;
    
    // Generic key-value storage for extensibility
    private Map<String, Object> attributes;
    
    /**
     * Initialize test context for a new scenario
     */
    public void initialize() {
        currentBatchId = "TEST_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
        accountData = new HashMap<>();
        segmentMappingData = new HashMap<>();
        db2Result = new HashMap<>();
        attributes = new HashMap<>();
        lastKafkaHeaders = new HashMap<>();
        log.info("Test Context initialized with Batch ID: {}", currentBatchId);
    }
    
    /**
     * Clear all context data (useful for cleanup)
     */
    public void clear() {
        currentTestId = null;
        currentBatchId = null;
        account = null;
        segmentMapping = null;
        targetUser = null;
        accountData.clear();
        segmentMappingData.clear();
        db2Result.clear();
        attributes.clear();
        lastKafkaHeaders.clear();
        lastAvroRecord = null;
        log.debug("Test Context cleared");
    }
    
    // Getters and Setters for test identifiers
    public String getCurrentTestId() {
        return currentTestId;
    }
    
    public void setCurrentTestId(String currentTestId) {
        this.currentTestId = currentTestId;
    }
    
    public String getCurrentBatchId() {
        return currentBatchId;
    }
    
    public void setCurrentBatchId(String currentBatchId) {
        this.currentBatchId = currentBatchId;
    }
    
    // Domain model getters/setters
    public Account getAccount() {
        return account;
    }
    
    public void setAccount(Account account) {
        this.account = account;
        if (account != null) {
            this.accountData = account.toMap();
        }
    }
    
    public AccountSegmentMapping getSegmentMapping() {
        return segmentMapping;
    }
    
    public void setSegmentMapping(AccountSegmentMapping segmentMapping) {
        this.segmentMapping = segmentMapping;
        if (segmentMapping != null) {
            this.segmentMappingData = segmentMapping.toMap();
        }
    }
    
    public TargetUser getTargetUser() {
        return targetUser;
    }
    
    public void setTargetUser(TargetUser targetUser) {
        this.targetUser = targetUser;
        if (targetUser != null) {
            this.db2Result = targetUser.toMap();
        }
    }
    
    // Legacy Map-based getters/setters (for backward compatibility)
    public Map<String, Object> getAccountData() {
        return accountData != null ? accountData : new HashMap<>();
    }
    
    public void setAccountData(Map<String, Object> accountData) {
        this.accountData = accountData != null ? accountData : new HashMap<>();
        // Try to convert to domain model if possible
        if (accountData != null && !accountData.isEmpty()) {
            try {
                this.account = Account.fromMap(accountData);
            } catch (Exception e) {
                log.debug("Could not convert accountData to Account model", e);
            }
        }
    }
    
    public Map<String, Object> getSegmentMappingData() {
        return segmentMappingData != null ? segmentMappingData : new HashMap<>();
    }
    
    public void setSegmentMappingData(Map<String, Object> segmentMappingData) {
        this.segmentMappingData = segmentMappingData != null ? segmentMappingData : new HashMap<>();
        // Try to convert to domain model if possible
        if (segmentMappingData != null && !segmentMappingData.isEmpty()) {
            try {
                this.segmentMapping = AccountSegmentMapping.fromMap(segmentMappingData);
            } catch (Exception e) {
                log.debug("Could not convert segmentMappingData to AccountSegmentMapping model", e);
            }
        }
    }
    
    public Map<String, Object> getDb2Result() {
        return db2Result != null ? db2Result : new HashMap<>();
    }
    
    public void setDb2Result(Map<String, Object> db2Result) {
        this.db2Result = db2Result != null ? db2Result : new HashMap<>();
        // Try to convert to domain model if possible
        if (db2Result != null && !db2Result.isEmpty()) {
            try {
                this.targetUser = TargetUser.fromMap(db2Result);
            } catch (Exception e) {
                log.debug("Could not convert db2Result to TargetUser model", e);
            }
        }
    }
    
    // Getters and Setters for Kafka/Avro
    public GenericRecord getLastAvroRecord() {
        return lastAvroRecord;
    }
    
    public void setLastAvroRecord(GenericRecord lastAvroRecord) {
        this.lastAvroRecord = lastAvroRecord;
    }
    
    public Map<String, String> getLastKafkaHeaders() {
        return lastKafkaHeaders != null ? lastKafkaHeaders : new HashMap<>();
    }
    
    public void setLastKafkaHeaders(Map<String, String> lastKafkaHeaders) {
        this.lastKafkaHeaders = lastKafkaHeaders != null ? lastKafkaHeaders : new HashMap<>();
    }
    
    // Generic attribute storage for extensibility
    public Object getAttribute(String key) {
        return attributes.get(key);
    }
    
    public void setAttribute(String key, Object value) {
        attributes.put(key, value);
    }
    
    public <T> T getAttribute(String key, Class<T> type) {
        Object value = attributes.get(key);
        if (value != null && type.isInstance(value)) {
            return type.cast(value);
        }
        return null;
    }
    
    public void removeAttribute(String key) {
        attributes.remove(key);
    }
    
    // Helper methods
    public boolean hasAccountData() {
        return accountData != null && !accountData.isEmpty();
    }
    
    public boolean hasSegmentMappingData() {
        return segmentMappingData != null && !segmentMappingData.isEmpty();
    }
    
    public boolean hasDb2Result() {
        return db2Result != null && !db2Result.isEmpty();
    }
    
    /**
     * Get account ID from account data
     */
    public String getAccountId() {
        if (account != null) {
            return account.accountId();
        }
        if (accountData != null && accountData.containsKey("account_id")) {
            return accountData.get("account_id").toString();
        }
        return currentTestId;
    }
}
