package com.example.demo.config;

import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

/**
 * Bridges Cucumber and Spring Boot for integration tests.
 *
 * Key points:
 * - Uses IntegrationTestConfig instead of main DemoApplication to avoid interference
 * - Disables web environment (faster startup) since tests are integration-style via Kafka/DB
 * - Activates the "integration" profile so Spring loads application-integration.yml
 * - Completely isolated from main application - no shared context
 */
@CucumberContextConfiguration
@SpringBootTest(
        classes = IntegrationTestConfig.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE
)
@ActiveProfiles("integration")
@TestPropertySource(locations = "classpath:application-integration.yml")
public class CucumberSpringContextConfig {
    // Intentionally empty — annotations are the important part.
}
