package com.example.demo.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import lombok.extern.slf4j.Slf4j;


/**
 * Configuration properties for integration test environment
 * Provides centralized access to all test-specific properties
 */
@Configuration
@Profile("test")
@ConfigurationProperties(prefix = "test")
@Data
@Slf4j
public class TestPropertiesConfig {

    /**
     * Prefix for test batch IDs (not used in current flow, but kept for future use)
     */
    private String batchIdPrefix = "TEST_";

    /**
     * Polling configuration
     */
    private PollingConfig polling = new PollingConfig();

    /**
     * Cleanup configuration
     */
    private CleanupConfig cleanup = new CleanupConfig();

    /**
     * External service configuration
     */
    private ExternalServiceConfig externalService = new ExternalServiceConfig();

    /**
     * Kafka test configuration
     */
    private KafkaConfig kafka = new KafkaConfig();

    /**
     * PostgreSQL test configuration
     */
    private PostgresConfig postgres = new PostgresConfig();

    /**
     * DB2 test configuration
     */
    private Db2Config db2 = new Db2Config();

    @PostConstruct
    public void logConfiguration() {
        log.info("Test Configuration Loaded:");
        log.info("  - Polling: max_attempts={}, delay_ms={}, timeout_ms={}",
                polling.maxAttempts, polling.delayMs, polling.timeoutMs);
        log.info("  - Cleanup: enabled={}, timeout_ms={}",
                cleanup.enabled, cleanup.timeoutMs);
        log.info("  - External Service: base_url={}, timeout_ms={}",
                externalService.baseUrl, externalService.timeoutMs);
    }

    /**
     * Polling configuration
     */
    @Data
    public static class PollingConfig {
        private Integer maxAttempts = 20;
        private Integer delayMs = 500;
        private Integer timeoutMs = 10000;
    }

    /**
     * Cleanup configuration
     */
    @Data
    public static class CleanupConfig {
        private Boolean enabled = true;
        private Integer delayAfterTestMs = 500;
        private Integer timeoutMs = 30000;
    }

    /**
     * External service configuration
     */
    @Data
    public static class ExternalServiceConfig {
        private String baseUrl = "http://localhost:8888";
        private Integer timeoutMs = 3000;
        private Integer retryAttempts = 1;
    }

    /**
     * Kafka test configuration
     */
    @Data
    public static class KafkaConfig {
        private String topic = "account-events";
        private Integer partition = 0;
        private Long timeout = 10000L;
    }

    /**
     * PostgreSQL test configuration
     */
    @Data
    public static class PostgresConfig {
        private Boolean resetDataBeforeTest = true;
        private Boolean resetDataAfterTest = true;
        private Integer connectionPoolSize = 5;
    }

    /**
     * DB2 test configuration
     */
    @Data
    public static class Db2Config {
        private Boolean resetDataBeforeTest = true;
        private Boolean resetDataAfterTest = true;
        private Integer connectionPoolSize = 5;
    }
}