package com.example.demo.steps;

import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

import java.util.logging.Logger;

/**
 * Cucumber hooks for global setup operations.
 * Note: Cleanup is handled in UserSyncEventsSteps class.
 */
public class Hooks {
    private static final Logger logger = Logger.getLogger(Hooks.class.getName());
    
    @Before
    public void beforeAllScenarios(Scenario scenario) {
        logger.info("=== Starting BDD Test Scenario: " + scenario.getName() + " ===");
    }
}

