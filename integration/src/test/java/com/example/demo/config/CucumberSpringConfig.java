package com.example.demo.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;

@TestConfiguration
@ComponentScan(basePackages = "com.example.demo")
@Import({KafkaConfig.class, Db2Config.class})
@EnableConfigurationProperties(KafkaTopicConfig.class)
public class CucumberSpringConfig {
    // Configuration class for Cucumber Spring integration
    // Scans all packages including context, repository, service, and steps
    // The cucumber-glue scope is automatically provided by cucumber-spring
}

