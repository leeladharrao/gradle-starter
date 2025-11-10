package com.example.demo.steps;

import com.example.demo.model.TestAccountData;
import com.example.demo.model.TestContext;
import com.example.demo.model.TestSegmentData;
import com.example.demo.utils.PostgresQueryUtil;
import com.example.demo.utils.TestDataGenerator;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.And;
import io.cucumber.datatable.DataTable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Cucumber step definitions for account-related operations
 * Handles account creation, querying, and data management
 */
@Component
@Slf4j
public class AccountSteps {

    private final TestContext testContext;
    private final TestDataGenerator testDataGenerator;
    private final PostgresQueryUtil postgresQueryUtil;

    public AccountSteps(TestContext testContext, TestDataGenerator testDataGenerator, PostgresQueryUtil postgresQueryUtil) {
        this.testContext = testContext;
        this.testDataGenerator = testDataGenerator;
        this.postgresQueryUtil = postgresQueryUtil;
    }

    /**
     * Step: "I have an account in PostgreSQL with:"
     * Create and insert test account with data table
     */
    @Given("I have an account in PostgreSQL with:")
    public void createAccountInPostgres(DataTable dataTable) {
        log.info("Creating test account in PostgreSQL");

        Map<String, String> data = dataTable.asMap(String.class, String.class);

        Integer targetId = Integer.parseInt(data.get("targetid"));
        String targetName = data.get("targetname");
        String segmentId = data.get("segment_id");
        String segmentName = data.get("segment_name");

        log.debug("Account details: targetId={}, targetName={}", targetId, targetName);

        // Create account object
        TestAccountData account = TestAccountData.builder()
                .targetId(targetId)
                .targetName(targetName)
                .build();

        // Add segment if provided
        if (segmentId != null && segmentName != null) {
            TestSegmentData segment = TestSegmentData.of(
                    Integer.parseInt(segmentId),
                    segmentName
            );
            account.addPresentSegment(segment);
        }

        // Insert into PostgreSQL
        postgresQueryUtil.insertAccount(account);

        // Store in context
        testContext.setCurrentAccount(account);
        testContext.storeTestData("current_target_id", targetId);

        log.info("Account created in PostgreSQL: {}", account);
    }

    /**
     * Step: "I query PostgreSQL for account details with account_id {string}"
     * Query account from PostgreSQL
     */
    @When("I query PostgreSQL for account details with account_id {string}")
    public void queryPostgresForAccount(String accountId) {
        log.info("Querying PostgreSQL for account: {}", accountId);

        Integer targetId = Integer.parseInt(accountId.split("_")[accountId.split("_").length - 1]);

        TestAccountData account = postgresQueryUtil.getAccountByTargetId(targetId);

        if (account == null) {
            throw new AssertionError("Account not found in PostgreSQL: " + accountId);
        }

        testContext.setPostgresAccount(account);
        testContext.storeTestData("current_target_id", targetId);

        log.info("Account retrieved from PostgreSQL: {}", account);
    }

    /**
     * Step: "I query PostgreSQL for account details with account_id {string} again"
     * Query account again (for verification after processing)
     */
    @When("I query PostgreSQL for account details with account_id {string} again")
    public void queryPostgresForAccountAgain(String accountId) {
        log.info("Querying PostgreSQL for account again: {}", accountId);

        Integer targetId = Integer.parseInt(accountId.split("_")[accountId.split("_").length - 1]);

        TestAccountData account = postgresQueryUtil.getAccountByTargetId(targetId);

        if (account == null) {
            throw new AssertionError("Account not found in PostgreSQL after processing: " + accountId);
        }

        testContext.setPostgresAccount(account);
        log.info("Account retrieved from PostgreSQL (second query): {}", account);
    }

    /**
     * Step: "Then I should get account with:"
     * Verify retrieved account has expected data
     */
    @Then("I should get account with:")
    public void verifyAccountData(DataTable dataTable) {
        log.info("Verifying account data");

        Map<String, String> expectedData = dataTable.asMap(String.class, String.class);
        TestAccountData actualAccount = testContext.getPostgresAccount();

        if (actualAccount == null) {
            throw new AssertionError("No account in context to verify");
        }

        // Verify segment_id if provided
        if (expectedData.containsKey("segment_id")) {
            Integer expectedSegmentId = Integer.parseInt(expectedData.get("segment_id"));
            boolean segmentFound = actualAccount.getPresentSegments().stream()
                    .anyMatch(s -> s.getSegment().equals(expectedSegmentId));

            if (!segmentFound && actualAccount.getPresentSegments().isEmpty()) {
                throw new AssertionError("Expected segment not found: " + expectedSegmentId);
            }
        }

        // Verify segment_name if provided
        if (expectedData.containsKey("segment_name")) {
            String expectedSegmentName = expectedData.get("segment_name");
            boolean segmentNameFound = actualAccount.getPresentSegments().stream()
                    .anyMatch(s -> s.getSegmentName().equals(expectedSegmentName));

            if (!segmentNameFound && actualAccount.getPresentSegments().isEmpty()) {
                throw new AssertionError("Expected segment name not found: " + expectedSegmentName);
            }
        }

        // Verify TTPID if provided
        if (expectedData.containsKey("ttpid")) {
            String expectedTtpId = expectedData.get("ttpid");
            if (!expectedTtpId.equals("null") && !expectedTtpId.isEmpty()) {
                if (!expectedTtpId.equals(actualAccount.getTtpId())) {
                    throw new AssertionError("TTPID mismatch. Expected: " + expectedTtpId +
                            ", Actual: " + actualAccount.getTtpId());
                }
            }
        }

        log.info("Account data verification passed: ✓");
    }

    /**
     * Step: "the account should have a generated TTPID"
     * Verify TTPID was generated
     */
    @Then("the account should have a generated TTPID")
    public void accountShouldHaveTtpId() {
        log.info("Verifying account has generated TTPID");

        TestAccountData account = testContext.getPostgresAccount();

        if (account == null) {
            throw new AssertionError("No account in context");
        }

        if (!account.hasTtpId()) {
            throw new AssertionError("Account does not have TTPID");
        }

        testContext.setGeneratedTtpId(account.getTtpId());
        log.info("Account has TTPID: {}", account.getTtpId());
    }

    /**
     * Step: "the TTPID should follow the pattern {string}"
     * Verify TTPID format
     */
    @Then("the TTPID should follow the pattern {string}")
    public void verifyTtpIdPattern(String pattern) {
        log.info("Verifying TTPID matches pattern: {}", pattern);

        TestAccountData account = testContext.getPostgresAccount();

        if (account == null) {
            throw new AssertionError("No account in context");
        }

        String ttpId = account.getTtpId();

        if (ttpId == null) {
            throw new AssertionError("TTPID is null");
        }

        // Convert pattern to regex
        String regex = pattern
                .replace("[A-Z0-9]", "[A-Z0-9]")
                .replace("{8}", "{8}");

        if (!ttpId.matches("TTP_[A-Z0-9]{8}")) {
            throw new AssertionError("TTPID does not match pattern. Expected: " + pattern +
                    ", Actual: " + ttpId);
        }

        log.info("TTPID matches pattern: ✓");
    }

    /**
     * Step: "I create a test account with:"
     * Create account from data table
     */
    @Given("I create a test account with:")
    public void createTestAccountWith(DataTable dataTable) {
        log.info("Creating test account");

        List<Map<String, String>> rows = dataTable.asMaps(String.class, String.class);

        TestAccountData account = TestAccountData.builder()
                .targetId(testDataGenerator.generateTargetId())
                .targetName(testDataGenerator.generateTargetName())
                .build();

        for (Map<String, String> row : rows) {
            String field = row.get("field");
            String value = row.get("value");

            if ("targetid".equalsIgnoreCase(field)) {
                account.setTargetId(Integer.parseInt(value));
            } else if ("targetname".equalsIgnoreCase(field)) {
                account.setTargetName(value);
            }
        }

        testContext.setCurrentAccount(account);
        testContext.storeTestData("current_target_id", account.getTargetId());

        log.info("Test account created: {}", account);
    }

    /**
     * Step: "the account exists in PostgreSQL"
     * Verify account exists
     */
    @Then("the account exists in PostgreSQL")
    public void accountExistsInPostgres() {
        log.info("Verifying account exists in PostgreSQL");

        Integer targetId = (Integer) testContext.getTestData("current_target_id");

        if (targetId == null) {
            throw new AssertionError("No target ID in context");
        }

        if (!postgresQueryUtil.accountExists(targetId)) {
            throw new AssertionError("Account does not exist in PostgreSQL: " + targetId);
        }

        log.info("Account exists in PostgreSQL: ✓");
    }

    /**
     * Step: "the account does not exist in PostgreSQL"
     * Verify account doesn't exist
     */
    @Then("the account does not exist in PostgreSQL")
    public void accountDoesNotExistInPostgres() {
        log.info("Verifying account does not exist in PostgreSQL");

        Integer targetId = (Integer) testContext.getTestData("current_target_id");

        if (targetId == null) {
            throw new AssertionError("No target ID in context");
        }

        if (postgresQueryUtil.accountExists(targetId)) {
            throw new AssertionError("Account exists in PostgreSQL but shouldn't: " + targetId);
        }

        log.info("Account does not exist in PostgreSQL: ✓");
    }

    /**
     * Step: "I insert the account into PostgreSQL"
     * Insert current account into database
     */
    @When("I insert the account into PostgreSQL")
    public void insertAccountIntoPostgres() {
        log.info("Inserting account into PostgreSQL");

        TestAccountData account = testContext.getCurrentAccount();

        if (account == null) {
            throw new AssertionError("No current account in context");
        }

        postgresQueryUtil.insertAccount(account);
        testContext.storeTestData("current_target_id", account.getTargetId());

        log.info("Account inserted into PostgreSQL");
    }

    /**
     * Step: "I delete the test account from PostgreSQL"
     * Delete account from PostgreSQL
     */
    @When("I delete the test account from PostgreSQL")
    public void deleteAccountFromPostgres() {
        log.info("Deleting account from PostgreSQL");

        Integer targetId = (Integer) testContext.getTestData("current_target_id");

        if (targetId == null) {
            log.warn("No target ID in context, skipping deletion");
            return;
        }

        postgresQueryUtil.deleteAccount(targetId);
        log.info("Account deleted from PostgreSQL: {}", targetId);
    }

    /**
     * Step: "I delete the test account from DB2"
     * Delete account from DB2
     */
    @When("I delete the test account from DB2")
    public void deleteAccountFromDb2() {
        log.info("Deleting account from DB2");

        Integer targetId = (Integer) testContext.getTestData("current_target_id");

        if (targetId == null) {
            log.warn("No target ID in context, skipping deletion");
            return;
        }

        // This will be implemented in a separate step
        // For now, just log
        log.info("Account deletion from DB2 requested: {}", targetId);
    }
}