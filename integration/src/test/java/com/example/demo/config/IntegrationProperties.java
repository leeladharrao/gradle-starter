package com.example.demo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Centralized configuration for integration tests.
 *
 * Values are pulled from application-integration.yml using the "integration" prefix.
 *
 * Example YAML:
 *
 * integration:
 *   kafka-topic: myapp.input.topic
 *   timeout-seconds: 180
 *   poll-interval-millis: 5000
 *   account-query: "SELECT account_id, segment_id FROM account_segment WHERE status = 'ACTIVE' LIMIT 1"
 *   db2-validation-query: "SELECT * FROM account_tpp WHERE account_id = ?"
 */
@Configuration
@ConfigurationProperties(prefix = "integration")
public class IntegrationProperties {

    /**
     * Kafka topic used for publishing integration events.
     */
    private String kafkaTopic;

    /**
     * Timeout (in seconds) to wait for application processing.
     */
    private long timeoutSeconds;

    /**
     * Poll interval (in milliseconds) when waiting for DB2 updates.
     */
    private long pollIntervalMillis;

    /**
     * SQL query used to fetch account and segment details from Postgres.
     */
    private String accountQuery;

    /**
     * SQL query used to validate linkage between account and tpp in DB2.
     */
    private String db2ValidationQuery;

    // --- Getters and Setters ---

    public String getKafkaTopic() {
        return kafkaTopic;
    }

    public void setKafkaTopic(String kafkaTopic) {
        this.kafkaTopic = kafkaTopic;
    }

    public long getTimeoutSeconds() {
        return timeoutSeconds;
    }

    public void setTimeoutSeconds(long timeoutSeconds) {
        this.timeoutSeconds = timeoutSeconds;
    }

    public long getPollIntervalMillis() {
        return pollIntervalMillis;
    }

    public void setPollIntervalMillis(long pollIntervalMillis) {
        this.pollIntervalMillis = pollIntervalMillis;
    }

    public String getAccountQuery() {
        return accountQuery;
    }

    public void setAccountQuery(String accountQuery) {
        this.accountQuery = accountQuery;
    }

    public String getDb2ValidationQuery() {
        return db2ValidationQuery;
    }

    public void setDb2ValidationQuery(String db2ValidationQuery) {
        this.db2ValidationQuery = db2ValidationQuery;
    }

    @Override
    public String toString() {
        return "IntegrationProperties{" +
                "kafkaTopic='" + kafkaTopic + '\'' +
                ", timeoutSeconds=" + timeoutSeconds +
                ", pollIntervalMillis=" + pollIntervalMillis +
                ", accountQuery='" + accountQuery + '\'' +
                ", db2ValidationQuery='" + db2ValidationQuery + '\'' +
                '}';
    }
}
