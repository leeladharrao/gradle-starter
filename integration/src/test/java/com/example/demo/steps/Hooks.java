package com.example.demo.steps;


import com.example.demo.config.IntegrationProperties;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Global setup and teardown hooks for Cucumber scenarios.
 *
 * Used to perform setup, cleanup, or cache invalidation before/after scenarios.
 */
@SpringBootTest
public class Hooks {

    private static final Logger log = LoggerFactory.getLogger(Hooks.class);

    @Autowired
    private IntegrationProperties props;

    @Before
    public void beforeScenario() {
        log.info("🔹 Starting Cucumber Scenario");
        if (props != null && props.getKafkaTopic() != null) {
            log.info("Using Kafka topic: {}", props.getKafkaTopic());
        }
        if (props != null && props.getTimeoutSeconds() > 0) {
            log.info("Integration timeout set to {} seconds", props.getTimeoutSeconds());
        }
        // Optional: clear application caches or reset states here
    }

    @After
    public void afterScenario() {
        log.info("🔹 Scenario completed. Cleaning up resources...");
        // Optional: perform teardown, cache invalidation, or log flushing
    }
}
