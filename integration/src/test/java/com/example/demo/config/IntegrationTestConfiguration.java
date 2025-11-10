package com.example.demo.config;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Spring Boot Test Configuration for Integration Tests
 * <p>
 * This configuration ensures:
 * 1. Main application is started (MyAppApplication)
 * 2. Test profile is active
 * 3. All Spring beans are available
 * 4. Kafka consumer is listening
 * 5. Databases are accessible
 */
@SpringBootTest(
        classes = com.example.demo.DemoApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("test")
class IntegrationTestConfiguration {

    /**
     * This configuration is applied to all Cucumber tests
     * via the @SpringBootTest and @ActiveProfiles annotations
     */
}
