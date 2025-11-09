package com.example.demo.config;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import io.cucumber.spring.CucumberContextConfiguration;

/**
 * Cucumber Spring Configuration
 * This class enables Spring Boot context for Cucumber tests
 */
@CucumberContextConfiguration
@SpringBootTest(classes = com.example.demo.DemoApplication.class)
@ActiveProfiles("bdd")
@TestPropertySource(locations = "classpath:application-bdd.yml")
public class CucumberSpringConfig {
    // This class is used to configure Cucumber with Spring Boot
}

