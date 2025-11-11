package com.example.demo.runners;

import io.cucumber.junit.platform.engine.Constants;
import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

/**
 * Test runner for user-sync-events BDD tests.
 * This runner executes Cucumber feature files without Spring Boot dependencies.
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features/user-sync-events.feature")
@ConfigurationParameter(key = Constants.PLUGIN_PROPERTY_NAME, 
                       value = "pretty, html:target/cucumber-report.html, json:target/cucumber-report.json")
@ConfigurationParameter(key = Constants.GLUE_PROPERTY_NAME, 
                       value = "com.example.demo.steps")
@ConfigurationParameter(key = Constants.FEATURES_PROPERTY_NAME, 
                       value = "src/test/resources/features")
public class UserSyncEventsTestRunner {
    // This class serves as a test suite configuration
    // JUnit Platform will discover and execute the Cucumber tests
}

