package com.example.demo.steps;

import com.example.demo.builder.TestDataBuilder;
import com.example.demo.client.PostgresClient;
import com.example.demo.config.ConfigProvider;
import com.example.demo.constants.ApplicationConstants;
import com.example.demo.constants.DatabaseConstants;
import com.example.demo.context.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Cucumber step definitions for database operations
 * Handles reading from PostgreSQL and setting up test data
 */
public class DatabaseSteps {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseSteps.class);
    private final TestContext context;
    private final PostgresClient postgresClient;
    private final ConfigProvider config;

    public DatabaseSteps(TestContext context) {
        this.context = context;
        this.postgresClient = PostgresClient.getInstance();
        this.config = ConfigProvider.getInstance();
    }

    /**
     * Step 1: Read from PostgreSQL - Get account and segment id
     * Example: Given I have a user account with id "TEST_001" in PostgreSQL
     */
    @Given("I have a user account with id {string} in PostgreSQL")
    public void createUserAccountInPostgres(String userId) {
        logger.info("Creating user account with id: {}", userId);

        // Create test data
        Map<String, Object> account = new HashMap<>();
        account.put(DatabaseConstants.COL_USER_ID, userId);
        account.put(DatabaseConstants.COL_USER_NAME, ApplicationConstants.TEST_USER_NAME_DEFAULT);
        account.put(DatabaseConstants.COL_USER_EMAIL, userId + ApplicationConstants.TEST_USER_EMAIL_DOMAIN);
        account.put(DatabaseConstants.COL_USER_STATUS, DatabaseConstants.STATUS_ACTIVE);
        account.put(DatabaseConstants.COL_USER_CREATED_AT, System.currentTimeMillis());

        // Insert into PostgreSQL (assumes users table exists)
        postgresClient.executeUpdate(DatabaseConstants.QUERY_INSERT_USER,
                account.get(DatabaseConstants.COL_USER_ID),
                account.get(DatabaseConstants.COL_USER_NAME),
                account.get(DatabaseConstants.COL_USER_EMAIL),
                account.get(DatabaseConstants.COL_USER_STATUS),
                account.get(DatabaseConstants.COL_USER_CREATED_AT)
        );

        // Store in context for later steps
        context.set(ApplicationConstants.CONTEXT_KEY_USER_ID, userId);
        context.set(ApplicationConstants.CONTEXT_KEY_USER_ACCOUNT, account);

        logger.info("User account created in PostgreSQL: {}", userId);
    }

    /**
     * Step 1: Read from PostgreSQL - Get segment
     * Example: And the user belongs to segment "PREMIUM"
     */
    @Given("the user belongs to segment {string}")
    public void assignSegmentToUser(String segment) {
        String userId = context.getString(ApplicationConstants.CONTEXT_KEY_USER_ID);
        logger.info("Assigning segment {} to user {}", segment, userId);

        // Create segment mapping
        Map<String, Object> mapping = TestDataBuilder.createSegmentMapping(userId, segment);

        // Insert into PostgreSQL (assumes account_segments table exists)
        postgresClient.executeUpdate(DatabaseConstants.QUERY_INSERT_ACCOUNT_SEGMENT,
                mapping.get(DatabaseConstants.COL_ACCOUNT_ID),
                mapping.get(DatabaseConstants.COL_SEGMENT),
                mapping.get(DatabaseConstants.COL_SEGMENT_RANK),
                mapping.get(DatabaseConstants.COL_EFFECTIVE_DATE)
        );

        // Store in context
        context.set(ApplicationConstants.CONTEXT_KEY_SEGMENT, segment);
        context.set(ApplicationConstants.CONTEXT_KEY_SEGMENT_MAPPING, mapping);

        logger.info("Segment {} assigned to user {}", segment, userId);
    }

    /**
     * Alternative: Create multiple users from a data table
     * Example: Given I have the following users in PostgreSQL
     *            | id      | segment |
     *            | TEST_002 | BASIC   |
     */
    @Given("I have the following users in PostgreSQL")
    public void createMultipleUsersInPostgres(io.cucumber.datatable.DataTable dataTable) {
        logger.info("Creating multiple users in PostgreSQL");

        java.util.List<Map<String, String>> rows = dataTable.asMaps(String.class, String.class);
        java.util.List<Map<String, Object>> users = new java.util.ArrayList<>();

        for (Map<String, String> row : rows) {
            String userId = row.get("id");
            String segment = row.get("segment");

            // Insert user
            postgresClient.executeUpdate(DatabaseConstants.QUERY_INSERT_USER,
                    userId,
                    ApplicationConstants.TEST_USER_NAME_DEFAULT,
                    userId + ApplicationConstants.TEST_USER_EMAIL_DOMAIN,
                    DatabaseConstants.STATUS_ACTIVE,
                    System.currentTimeMillis()
            );

            // Insert segment
            int segmentRank = DatabaseConstants.SEGMENT_PREMIUM.equals(segment) ? DatabaseConstants.RANK_PREMIUM :
                    DatabaseConstants.SEGMENT_STANDARD.equals(segment) ? DatabaseConstants.RANK_STANDARD :
                    DatabaseConstants.RANK_BASIC;
            postgresClient.executeUpdate(DatabaseConstants.QUERY_INSERT_ACCOUNT_SEGMENT,
                    userId,
                    segment,
                    segmentRank,
                    System.currentTimeMillis()
            );

            Map<String, Object> user = new HashMap<>();
            user.put("id", userId);
            user.put("segment", segment);
            users.add(user);

            logger.info("User created: {} with segment: {}", userId, segment);
        }

        context.set("users", users);
    }

    /**
     * Step 4: Query PostgreSQL for additional mapping data
     * Example: When I query PostgreSQL for mapping data
     */
    @When("I query PostgreSQL for mapping data")
    public void queryPostgresForMappingData() {
        String userId = context.getString(ApplicationConstants.CONTEXT_KEY_USER_ID);
        logger.info("Querying PostgreSQL for mapping data for user: {}", userId);

        // Get segment mapping data
        Map<String, Object> mapping = postgresClient.executeQuerySingle(DatabaseConstants.QUERY_SELECT_SEGMENT_MAPPING, userId);

        if (mapping != null) {
            context.set(ApplicationConstants.CONTEXT_KEY_POSTGRES_MAPPING_DATA, mapping);
            logger.info("Mapping data found: {}", mapping);
        } else {
            logger.warn("No mapping data found for user: {}", userId);
        }
    }

    /**
     * Query to verify source data before sync
     */
    @When("I verify the user data exists in PostgreSQL")
    public void verifyUserDataInPostgres() {
        String userId = context.getString(ApplicationConstants.CONTEXT_KEY_USER_ID);
        logger.info("Verifying user data in PostgreSQL for: {}", userId);

        Map<String, Object> user = postgresClient.executeQuerySingle(DatabaseConstants.QUERY_SELECT_USER_BY_ID, userId);

        if (user == null) {
            throw new AssertionError(String.format(ApplicationConstants.ERROR_USER_NOT_FOUND, userId));
        }

        context.set(ApplicationConstants.CONTEXT_KEY_POSTGRES_USER_DATA, user);
        logger.info("User data verified in PostgreSQL: {}", user);
    }

    /**
     * Get user count from PostgreSQL for validation
     */
    @When("I count the users in PostgreSQL")
    public void countUsersInPostgres() {
        Object result = postgresClient.queryValue(DatabaseConstants.QUERY_COUNT_USERS, config.getTestDataPrefix() + "%");
        int count = result != null ? ((Number) result).intValue() : 0;

        context.set(ApplicationConstants.CONTEXT_KEY_POSTGRES_USER_COUNT, count);
        logger.info("User count in PostgreSQL: {}", count);
    }

    /**
     * Utility: Get specific user data
     */
    @When("I retrieve user {string} from PostgreSQL")
    public void retrieveUserFromPostgres(String userId) {
        logger.info("Retrieving user from PostgreSQL: {}", userId);

        Map<String, Object> user = postgresClient.getUserById(userId);
        if (user == null) {
            throw new AssertionError(String.format(ApplicationConstants.ERROR_USER_NOT_FOUND, userId));
        }

        context.set(ApplicationConstants.CONTEXT_KEY_CURRENT_USER, user);
        logger.info("User retrieved: {}", user);
    }

    /**
     * Utility: Get segment mapping for user
     */
    @When("I retrieve segment mapping for user {string}")
    public void retrieveSegmentMapping(String userId) {
        logger.info("Retrieving segment mapping for user: {}", userId);

        Map<String, Object> mapping = postgresClient.getSegmentMapping(userId);
        if (mapping == null) {
            throw new AssertionError(String.format(ApplicationConstants.ERROR_SEGMENT_MAPPING_NOT_FOUND, userId));
        }

        context.set(ApplicationConstants.CONTEXT_KEY_SEGMENT_MAPPING_DATA, mapping);
        logger.info("Segment mapping retrieved: {}", mapping);
    }
}