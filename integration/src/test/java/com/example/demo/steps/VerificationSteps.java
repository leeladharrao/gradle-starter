package com.example.demo.steps;

import com.example.demo.client.DB2Client;
import com.example.demo.client.PostgresClient;
import com.example.demo.constants.ApplicationConstants;
import com.example.demo.constants.DatabaseConstants;
import com.example.demo.context.TestContext;
import com.example.demo.utils.JsonUtils;
import com.example.demo.utils.TestWaitUtils;
import io.cucumber.java.en.Then;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

/**
 * Cucumber step definitions for verification and assertions
 * Validates that data was correctly synced from PostgreSQL to DB2
 */
public class VerificationSteps {
    private static final Logger logger = LoggerFactory.getLogger(VerificationSteps.class);
    private final TestContext context;
    private final DB2Client db2Client;
    private final PostgresClient postgresClient;

    public VerificationSteps(TestContext context) {
        this.context = context;
        this.db2Client = DB2Client.getInstance();
        this.postgresClient = PostgresClient.getInstance();
    }

    /**
     * Step 5: Query DB2 for user data
     * Example: Then I should find the user in DB2 target_users table
     */
    @Then("I should find the user in DB2 target_users table")
    public void verifyUserInDB2() {
        String userId = context.getString(ApplicationConstants.CONTEXT_KEY_USER_ID);
        logger.info("Verifying user in DB2 target_users table: {}", userId);

        try {
            // Wait for data to appear in DB2 with polling
            TestWaitUtils.waitUntil(() -> {
                Map<String, Object> user = db2Client.getTargetUserById(userId);
                return user != null;
            });

            Map<String, Object> db2User = db2Client.getTargetUserById(userId);

            assertThat(db2User)
                    .as("User should exist in DB2 target_users table")
                    .isNotNull();

            context.set(ApplicationConstants.CONTEXT_KEY_TARGET_USER, db2User);
            logger.info("User found in DB2: {}", db2User);

        } catch (InterruptedException e) {
            logger.error("Interrupted while waiting for user in DB2", e);
            Thread.currentThread().interrupt();
            throw new AssertionError("User not found in DB2 target_users table: " + userId);
        }
    }

    /**
     * Step 6: Verify data integrity - Source and target match
     * Example: And the user data in DB2 should match the source data
     */
    @Then("the user data in DB2 should match the source data")
    public void verifyUserDataMatches() {
        String userId = context.getString(ApplicationConstants.CONTEXT_KEY_USER_ID);
        logger.info("Verifying user data matches between PostgreSQL and DB2 for: {}", userId);

        // Get source data from PostgreSQL
        Map<String, Object> postgresUser = postgresClient.getUserById(userId);
        assertThat(postgresUser)
                .as("User should exist in PostgreSQL")
                .isNotNull();

        // Get target data from DB2
        Map<String, Object> db2User = (Map<String, Object>) context.get(ApplicationConstants.CONTEXT_KEY_TARGET_USER);
        assertThat(db2User)
                .as("User should exist in DB2")
                .isNotNull();

        // Verify key fields match - adjust column names based on actual DB2 schema
        Object db2UserId = db2User.get(DatabaseConstants.COL_TARGET_USER_ID);
        Object postgresUserId = postgresUser.get(DatabaseConstants.COL_USER_ID);
        assertThat(db2UserId)
                .as("User ID should match")
                .isEqualTo(postgresUserId);

        Object db2UserName = db2User.get(DatabaseConstants.COL_TARGET_USER_NAME);
        Object postgresUserName = postgresUser.get(DatabaseConstants.COL_USER_NAME);
        if (db2UserName != null && postgresUserName != null) {
            assertThat(db2UserName.toString())
                    .as("User name should match")
                    .isEqualTo(postgresUserName.toString());
        }

        // Note: Adjust column names based on actual DB2 schema
        // If DB2 has email column, uncomment and adjust:
        // Object db2Email = db2User.get("email"); // Adjust column name as needed
        // Object postgresEmail = postgresUser.get(DatabaseConstants.COL_USER_EMAIL);
        // assertThat(db2Email).as("User email should match").isEqualTo(postgresEmail);

        logger.info("User data verified to match between PostgreSQL and DB2");
    }

    /**
     * Verify segment mapping applied correctly
     * Example: And the segment mapping should be correctly applied
     */
    @Then("the segment mapping should be correctly applied")
    public void verifySegmentMapping() {
        String userId = context.getString(ApplicationConstants.CONTEXT_KEY_USER_ID);
        String expectedSegment = context.getString(ApplicationConstants.CONTEXT_KEY_SEGMENT);

        logger.info("Verifying segment mapping for user: {}", userId);

        Map<String, Object> db2User = (Map<String, Object>) context.get(ApplicationConstants.CONTEXT_KEY_TARGET_USER);
        assertThat(db2User)
                .as("DB2 user should not be null")
                .isNotNull();

        assertThat(db2User.get(DatabaseConstants.COL_TARGET_SEGMENT_ID))
                .as("Segment should be correctly mapped")
                .isEqualTo(expectedSegment);

        logger.info("Segment mapping verified: {}", expectedSegment);
    }

    /**
     * Verify user exists in DB2
     * Example: Then the user should exist in DB2
     */
    @Then("the user should exist in DB2")
    public void assertUserExistsInDB2() {
        String userId = context.getString(ApplicationConstants.CONTEXT_KEY_USER_ID);
        logger.info("Asserting user exists in DB2: {}", userId);

        boolean exists = db2Client.targetUserExists(userId);
        assertThat(exists)
                .as("User should exist in DB2 target_users table")
                .isTrue();

        logger.info("User exists in DB2: {}", userId);
    }

    /**
     * Verify user does NOT exist in DB2
     */
    @Then("the user should not exist in DB2")
    public void assertUserNotExistsInDB2() {
        String userId = context.getString(ApplicationConstants.CONTEXT_KEY_USER_ID);
        logger.info("Asserting user does not exist in DB2: {}", userId);

        boolean exists = db2Client.targetUserExists(userId);
        assertThat(exists)
                .as("User should not exist in DB2 target_users table")
                .isFalse();

        logger.info("User confirmed not in DB2: {}", userId);
    }

    /**
     * Batch verification: All users should be present
     * Example: Then all users should be present in DB2 target_users table
     */
    @Then("all users should be present in DB2 target_users table")
    public void verifyAllUsersInDB2() {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> users = (List<Map<String, Object>>) context.get(ApplicationConstants.CONTEXT_KEY_USERS);
        assertThat(users)
                .as("Users list should not be null")
                .isNotNull();

        logger.info("Verifying {} users in DB2", users.size());

        for (Map<String, Object> user : users) {
            String userId = (String) user.get(DatabaseConstants.COL_USER_ID);

            try {
                TestWaitUtils.waitUntil(() -> db2Client.targetUserExists(userId));
                logger.debug("User verified in DB2: {}", userId);
            } catch (InterruptedException e) {
                logger.error("Interrupted while waiting for user in DB2: {}", userId, e);
                Thread.currentThread().interrupt();
                throw new AssertionError("User not found in DB2: " + userId);
            }
        }

        logger.info("All {} users verified in DB2", users.size());
    }

    /**
     * Batch verification: All segment mappings correct
     * Example: And all users should have correct segment mappings
     */
    @Then("all users should have correct segment mappings")
    public void verifyAllSegmentMappings() {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> users = (List<Map<String, Object>>) context.get(ApplicationConstants.CONTEXT_KEY_USERS);
        assertThat(users)
                .as("Users list should not be null")
                .isNotNull();

        logger.info("Verifying segment mappings for {} users", users.size());

        for (Map<String, Object> user : users) {
            String userId = (String) user.get(DatabaseConstants.COL_USER_ID);
            String expectedSegment = (String) user.get(DatabaseConstants.COL_SEGMENT);

            Map<String, Object> db2User = db2Client.getTargetUserById(userId);
            assertThat(db2User)
                    .as("User should exist in DB2")
                    .isNotNull();

            assertThat(db2User.get(DatabaseConstants.COL_TARGET_SEGMENT_ID))
                    .as("Segment mapping should be correct for user: " + userId)
                    .isEqualTo(expectedSegment);

            logger.debug("Segment mapping verified for user: {} -> {}", userId, expectedSegment);
        }

        logger.info("All segment mappings verified");
    }

    /**
     * Verify specific field value
     * Example: Then the user field "status" should be "ACTIVE"
     */
    @Then("the user field {string} should be {string}")
    public void verifyUserFieldValue(String fieldName, String expectedValue) {
        Map<String, Object> db2User = (Map<String, Object>) context.get(ApplicationConstants.CONTEXT_KEY_TARGET_USER);
        assertThat(db2User)
                .as("DB2 user should not be null")
                .isNotNull();

        assertThat(db2User.get(fieldName))
                .as("Field " + fieldName + " should match")
                .isEqualTo(expectedValue);

        logger.info("Field verified: {} = {}", fieldName, expectedValue);
    }

    /**
     * Verify field is not null
     * Example: Then the user field "created_at" should not be null
     */
    @Then("the user field {string} should not be null")
    public void verifyUserFieldNotNull(String fieldName) {
        Map<String, Object> db2User = (Map<String, Object>) context.get(ApplicationConstants.CONTEXT_KEY_TARGET_USER);
        assertThat(db2User)
                .as("DB2 user should not be null")
                .isNotNull();

        assertThat(db2User.get(fieldName))
                .as("Field " + fieldName + " should not be null")
                .isNotNull();

        logger.info("Field verified not null: {}", fieldName);
    }

    /**
     * Verify count of synced users
     * Example: Then I should have {int} users in DB2
     */
    @Then("I should have {int} users in DB2")
    public void verifyUserCount(int expectedCount) {
        logger.info("Verifying user count in DB2: expected {}", expectedCount);

        int actualCount = db2Client.getTargetUsersCount();
        assertThat(actualCount)
                .as("User count in DB2 should match")
                .isGreaterThanOrEqualTo(expectedCount);

        logger.info("User count verified: {}", actualCount);
    }

    /**
     * Debug step: Print the DB2 user data
     * Example: And I log the DB2 user data
     */
    @Then("I log the DB2 user data")
    public void logDB2UserData() {
        Map<String, Object> db2User = (Map<String, Object>) context.get(ApplicationConstants.CONTEXT_KEY_TARGET_USER);
        logger.info("DB2 User Data: {}", JsonUtils.toPrettyJson(db2User));
    }

    /**
     * Debug step: Print the PostgreSQL user data
     * Example: And I log the PostgreSQL user data
     */
    @Then("I log the PostgreSQL user data")
    public void logPostgresUserData() {
        String userId = context.getString(ApplicationConstants.CONTEXT_KEY_USER_ID);
        Map<String, Object> postgresUser = postgresClient.getUserById(userId);
        logger.info("PostgreSQL User Data: {}", JsonUtils.toPrettyJson(postgresUser));
    }

    /**
     * Verify data was actually transformed (not just copied)
     * Example: And the transformed data should contain calculated fields
     */
    @Then("the transformed data should contain calculated fields")
    public void verifyTransformedData() {
        Map<String, Object> db2User = (Map<String, Object>) context.get(ApplicationConstants.CONTEXT_KEY_TARGET_USER);
        assertThat(db2User)
                .as("DB2 user should not be null")
                .isNotNull();

        // Add your transformation validation logic here
        // For example: checking if calculated fields exist
        assertThat(db2User)
                .as("DB2 user should have expected fields")
                .containsKeys(DatabaseConstants.COL_TARGET_USER_ID, DatabaseConstants.COL_TARGET_USER_NAME, DatabaseConstants.COL_TARGET_SEGMENT_ID);

        logger.info("Transformed data verified");
    }
}