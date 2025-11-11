package com.example.demo.config;

import com.example.demo.constants.ApplicationConstants;
import com.example.demo.config.PropertyReader;

/**
 * Centralized configuration provider for integration tests
 * Provides easy access to all configuration properties
 */
public class ConfigProvider {
    private static ConfigProvider instance;

    private ConfigProvider() {
    }

    public static synchronized ConfigProvider getInstance() {
        if (instance == null) {
            instance = new ConfigProvider();
        }
        return instance;
    }

    // PostgreSQL
    public String getPostgresHost() {
        return PropertyReader.get(ApplicationConstants.CONFIG_KEY_POSTGRES_HOST);
    }

    public int getPostgresPort() {
        return PropertyReader.getInt(ApplicationConstants.CONFIG_KEY_POSTGRES_PORT);
    }

    public String getPostgresDatabase() {
        return PropertyReader.get(ApplicationConstants.CONFIG_KEY_POSTGRES_DATABASE);
    }

    public String getPostgresUser() {
        return PropertyReader.get(ApplicationConstants.CONFIG_KEY_POSTGRES_USER);
    }

    public String getPostgresPassword() {
        return PropertyReader.get(ApplicationConstants.CONFIG_KEY_POSTGRES_PASSWORD);
    }

    public int getPostgresConnectionTimeout() {
        return PropertyReader.getInt(ApplicationConstants.CONFIG_KEY_POSTGRES_CONNECTION_TIMEOUT,
                (int) ApplicationConstants.CONNECTION_POOL_CONNECTION_TIMEOUT_DEFAULT_MS);
    }

    public int getPostgresMaxPoolSize() {
        return PropertyReader.getInt(ApplicationConstants.CONFIG_KEY_POSTGRES_MAX_POOL_SIZE,
                ApplicationConstants.CONNECTION_POOL_MAX_SIZE_DEFAULT);
    }

    // DB2
    public String getDb2Host() {
        return PropertyReader.get(ApplicationConstants.CONFIG_KEY_DB2_HOST);
    }

    public int getDb2Port() {
        return PropertyReader.getInt(ApplicationConstants.CONFIG_KEY_DB2_PORT);
    }

    public String getDb2Database() {
        return PropertyReader.get(ApplicationConstants.CONFIG_KEY_DB2_DATABASE);
    }

    public String getDb2User() {
        return PropertyReader.get(ApplicationConstants.CONFIG_KEY_DB2_USER);
    }

    public String getDb2Password() {
        return PropertyReader.get(ApplicationConstants.CONFIG_KEY_DB2_PASSWORD);
    }

    public int getDb2ConnectionTimeout() {
        return PropertyReader.getInt(ApplicationConstants.CONFIG_KEY_DB2_CONNECTION_TIMEOUT,
                (int) ApplicationConstants.CONNECTION_POOL_CONNECTION_TIMEOUT_DEFAULT_MS);
    }

    public int getDb2MaxPoolSize() {
        return PropertyReader.getInt(ApplicationConstants.CONFIG_KEY_DB2_MAX_POOL_SIZE,
                ApplicationConstants.CONNECTION_POOL_MAX_SIZE_DEFAULT);
    }

    // Kafka
    public String getKafkaBootstrapServers() {
        return PropertyReader.get(ApplicationConstants.CONFIG_KEY_KAFKA_BOOTSTRAP_SERVERS);
    }

    public String getKafkaTopicUserSyncEvents() {
        return PropertyReader.get(ApplicationConstants.CONFIG_KEY_KAFKA_TOPIC_USER_SYNC_EVENTS,
                ApplicationConstants.KAFKA_TOPIC_USER_SYNC_EVENTS);
    }

    public String getKafkaConsumerGroup() {
        return PropertyReader.get(ApplicationConstants.CONFIG_KEY_KAFKA_CONSUMER_GROUP);
    }

    public String getKafkaProducerAcks() {
        return PropertyReader.get(ApplicationConstants.CONFIG_KEY_KAFKA_PRODUCER_ACKS,
                ApplicationConstants.KAFKA_PRODUCER_ACKS_DEFAULT);
    }

    public int getKafkaProducerRetries() {
        return PropertyReader.getInt(ApplicationConstants.CONFIG_KEY_KAFKA_PRODUCER_RETRIES,
                ApplicationConstants.KAFKA_PRODUCER_RETRIES_DEFAULT);
    }

    public String getSchemaRegistryUrl() {
        return PropertyReader.get(ApplicationConstants.CONFIG_KEY_KAFKA_SCHEMA_REGISTRY_URL,
                "http://localhost:8081");
    }

    // Test Configuration
    public long getTestWaitTimeout() {
        return PropertyReader.getLong(ApplicationConstants.CONFIG_KEY_TEST_WAIT_TIMEOUT,
                ApplicationConstants.TEST_WAIT_TIMEOUT_DEFAULT_MS);
    }

    public long getTestWaitPollInterval() {
        return PropertyReader.getLong(ApplicationConstants.CONFIG_KEY_TEST_WAIT_POLL_INTERVAL,
                ApplicationConstants.TEST_WAIT_POLL_INTERVAL_DEFAULT_MS);
    }

    public String getTestDataPrefix() {
        return PropertyReader.get(ApplicationConstants.CONFIG_KEY_TEST_DATA_PREFIX,
                ApplicationConstants.TEST_DATA_PREFIX_DEFAULT);
    }

    public boolean isCleanupEnabled() {
        return PropertyReader.getBoolean(ApplicationConstants.CONFIG_KEY_TEST_CLEANUP_ENABLED, true);
    }

    public String getEnvironment() {
        return PropertyReader.get(ApplicationConstants.CONFIG_KEY_ENVIRONMENT, "test");
    }
}