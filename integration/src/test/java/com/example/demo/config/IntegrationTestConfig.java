package com.example.demo.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;

/**
 * Test configuration for integration tests.
 * This configuration is completely isolated from the main application.
 * It only loads test-specific beans and configurations.
 */
@TestConfiguration
@ComponentScan(basePackages = {
    "com.example.demo.kafka",
    "com.example.demo.db",
    "com.example.demo.steps",
    "com.example.demo.utils",
    "com.example.demo.service"
})
@Import({DataSourceTestConfig.class, KafkaTestConfig.class})
@EnableConfigurationProperties(IntegrationProperties.class)
public class IntegrationTestConfig {
    // Test-specific configuration only - no main application classes
}

