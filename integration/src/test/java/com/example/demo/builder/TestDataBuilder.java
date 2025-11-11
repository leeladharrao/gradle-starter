package com.example.demo.builder;

import com.example.demo.config.ConfigProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * Builder for creating test data and fixtures
 * Provides methods to generate test users, accounts, and related data
 */
public class TestDataBuilder {
    private static final Logger logger = LoggerFactory.getLogger(TestDataBuilder.class);
    private static final String TEST_PREFIX = ConfigProvider.getInstance().getTestDataPrefix();
    private static int counter = 0;

    /**
     * Create a test user ID with unique suffix
     */
    public static String generateUserId() {
        return TEST_PREFIX + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * Create a specific test user ID
     */
    public static String createTestUserId(String suffix) {
        return TEST_PREFIX + suffix;
    }

    /**
     * Create test account data for PostgreSQL
     */
    public static Map<String, Object> createTestAccount() {
        Map<String, Object> account = new LinkedHashMap<>();
        account.put("id", generateUserId());
        account.put("name", "Test Account " + (++counter));
        account.put("email", "test" + counter + "@example.com");
        account.put("status", "ACTIVE");
        account.put("created_at", System.currentTimeMillis());

        logger.debug("Test account created: {}", account);
        return account;
    }

    /**
     * Create test account with specific ID
     */
    public static Map<String, Object> createTestAccount(String accountId) {
        Map<String, Object> account = createTestAccount();
        account.put("id", accountId);
        return account;
    }

    /**
     * Create test segment mapping
     */
    public static Map<String, Object> createSegmentMapping(String accountId, String segment) {
        Map<String, Object> mapping = new LinkedHashMap<>();
        mapping.put("account_id", accountId);
        mapping.put("segment", segment);
        mapping.put("segment_rank", getSegmentRank(segment));
        mapping.put("effective_date", System.currentTimeMillis());

        logger.debug("Segment mapping created: {}", mapping);
        return mapping;
    }

    /**
     * Get segment rank based on segment type
     */
    private static int getSegmentRank(String segment) {
        return switch (segment) {
            case "PREMIUM" -> 1;
            case "STANDARD" -> 2;
            case "BASIC" -> 3;
            default -> 9;
        };
    }

    /**
     * Create multiple test accounts
     */
    public static List<Map<String, Object>> createTestAccounts(int count) {
        List<Map<String, Object>> accounts = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            accounts.add(createTestAccount());
        }
        logger.debug("Created {} test accounts", count);
        return accounts;
    }

    /**
     * Create test data set with accounts and segments
     */
    public static List<Map<String, Object>> createTestDataSet(int accountCount) {
        List<Map<String, Object>> dataSet = new ArrayList<>();
        String[] segments = {"PREMIUM", "STANDARD", "BASIC"};

        for (int i = 0; i < accountCount; i++) {
            Map<String, Object> data = new LinkedHashMap<>();
            String accountId = generateUserId();
            data.put("accountId", accountId);
            data.put("segment", segments[i % segments.length]);
            data.put("action", "SYNC");
            dataSet.add(data);
        }

        logger.debug("Test data set created with {} entries", accountCount);
        return dataSet;
    }

    /**
     * Reset counter (call this between test suites)
     */
    public static void reset() {
        counter = 0;
        logger.debug("Test data builder counter reset");
    }

    /**
     * Create Kafka message data
     */
    public static Map<String, Object> createKafkaMessageData(String userId, String accountId, String segment) {
        Map<String, Object> message = new LinkedHashMap<>();
        message.put("userId", userId);
        message.put("accountId", accountId);
        message.put("segment", segment);
        message.put("action", "SYNC");
        message.put("timestamp", System.currentTimeMillis());

        return message;
    }

    /**
     * Create batch of Kafka messages
     */
    public static List<Map<String, Object>> createKafkaMessageBatch(List<Map<String, Object>> accounts) {
        List<Map<String, Object>> messages = new ArrayList<>();

        for (Map<String, Object> account : accounts) {
            String accountId = (String) account.get("accountId");
            String segment = (String) account.get("segment");
            String userId = (String) account.get("userId");

            if (userId == null) {
                userId = generateUserId();
            }

            messages.add(createKafkaMessageData(userId, accountId, segment));
        }

        return messages;
    }

    /**
     * Verify test data structure
     */
    public static boolean validateTestData(Map<String, Object> data, String... requiredKeys) {
        for (String key : requiredKeys) {
            if (!data.containsKey(key) || data.get(key) == null) {
                logger.error("Required field missing: {}", key);
                return false;
            }
        }
        return true;
    }
}