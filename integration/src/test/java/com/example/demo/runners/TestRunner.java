package com.example.demo.runners;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.IncludeEngines;
import static io.cucumber.junit.platform.engine.Constants.*;

@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
// Scans all step definition packages (steps, steps.user, steps.common, etc.)
// This follows Spring Boot package organization pattern:
// - config/     : Configuration classes (like Spring Boot @Configuration)
// - repository/ : Data access layer (like Spring Boot @Repository)
// - service/    : Business logic layer (like Spring Boot @Service)
// - steps/      : Step definitions organized by domain/feature
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "com.example.demo.steps")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "pretty, html:target/cucumber-report.html")
public class TestRunner {
}
