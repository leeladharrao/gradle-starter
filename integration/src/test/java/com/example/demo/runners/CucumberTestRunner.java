package com.example.demo.runners;

import io.cucumber.junit.platform.engine.Constants;
import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;
import lombok.extern.slf4j.Slf4j;

/**
 * Cucumber test runner for E2E integration tests
 *
 * This class serves as the entry point for all Cucumber BDD tests.
 * It starts the main application (MyAppApplication) which contains the
 * Kafka consumer that will listen to messages during tests.
 *
 * Execution Flow:
 * 1. CucumberTestRunner starts
 * 2. Spring starts MyAppApplication context (main app)
 * 3. Kafka consumer bean is activated and listening
 * 4. Cucumber loads and executes feature files
 * 5. Test steps interact with running application
 * 6. Consumer processes Kafka messages as they arrive
 * 7. Tests verify results in databases
 *
 * No modifications to main application code are required.
 * The main app runs as-is, consuming messages from Kafka.
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = Constants.GLUE_PROPERTY_NAME,
        value = "com.example.myapp.integrations.steps,com.example.myapp.integrations.hooks")
@ConfigurationParameter(key = Constants.FEATURES_PROPERTY_NAME,
        value = "classpath:features")
@ConfigurationParameter(key = Constants.PLUGIN_PROPERTY_NAME,
        value = "pretty, json:target/cucumber-report.json, html:target/cucumber-report.html")
@ConfigurationParameter(key = Constants.PLUGIN_PUBLISH_QUIET_PROPERTY_NAME,
        value = "true")
@Slf4j
public class CucumberTestRunner {

    static {
        log.info("========== CUCUMBER TEST RUNNER INITIALIZED ==========");
        log.info("Feature files: classpath:features");
        log.info("Glue paths: com.example.myapp.integrations.steps, com.example.myapp.integrations.hooks");
        log.info("Reports: target/cucumber-report.json, target/cucumber-report.html");
    }

    /**
     * Static initialization block to log runner configuration
     * Runs once when class is loaded
     */
    static void logConfiguration() {
        log.info("========== CUCUMBER CONFIGURATION ==========");
        log.info("Runner: CucumberTestRunner");
        log.info("Engine: Cucumber");
        log.info("Feature Location: classpath:features");
        log.info("Step Glue: com.example.myapp.integrations.steps");
        log.info("Hook Glue: com.example.myapp.integrations.hooks");
        log.info("Report Format: JSON + HTML");
        log.info("=========================================");
    }
}

/**
 * Test Execution Notes:
 *
 * 1. BEFORE EACH SCENARIO:
 *    - BeforeHook.setupLoggingContext() - Setup logging
 *    - BeforeHook.setScenarioName() - Set scenario name
 *    - BeforeHook.beforeScenario() - Initialize context, verify connectivity
 *
 * 2. SCENARIO STEPS EXECUTE:
 *    - Step definitions from steps package execute
 *    - Each step has pre/post logging
 *    - Context is shared across steps
 *
 * 3. AFTER EACH SCENARIO:
 *    - AfterHook.afterScenario() - Log result, cleanup
 *    - AfterHook.afterScenarioFailure() - Log failure details
 *    - AfterHook.waitBeforeNextTest() - Wait 500ms
 *    - DatabaseResetHook hooks - Conditional cleanup
 *
 * 4. REPORTS GENERATED:
 *    - target/cucumber-report.json (for CI/CD integration)
 *    - target/cucumber-report.html (for viewing)
 *
 * IMPORTANT: No changes to MyAppApplication.java are required.
 * The application runs as-is with its Kafka consumer listening.
 */

/**
 * Running the Tests:
 *
 * From root directory:
 *   gradle integrations:integrationTest
 *
 * Run specific feature:
 *   gradle integrations:integrationTest --tests "*account-ttpid-sync*"
 *
 * Run with specific tags:
 *   gradle integrations:integrationTest -Dcucumber.filter.tags="@smoke"
 *
 * View HTML report:
 *   open integrations/build/reports/cucumber-report.html
 */