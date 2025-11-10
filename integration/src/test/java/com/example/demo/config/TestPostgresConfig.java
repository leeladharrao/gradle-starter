package com.example.demo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import javax.sql.DataSource;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import lombok.extern.slf4j.Slf4j;

/**
 * Configuration for PostgreSQL test database connection
 * Creates a DataSource bean for accessing test PostgreSQL database
 */
@Configuration
@Profile("test")
@Slf4j
public class TestPostgresConfig {

    @Value("${postgres.datasource.url}")
    private String postgresUrl;

    @Value("${postgres.datasource.username}")
    private String postgresUsername;

    @Value("${postgres.datasource.password}")
    private String postgresPassword;

    @Value("${postgres.datasource.driver-class-name}")
    private String postgresDriverClassName;

    @Value("${postgres.datasource.hikari.maximum-pool-size:5}")
    private int maximumPoolSize;

    @Value("${postgres.datasource.hikari.minimum-idle:2}")
    private int minimumIdle;

    @Value("${postgres.datasource.hikari.connection-timeout:30000}")
    private long connectionTimeout;

    @Value("${postgres.datasource.hikari.idle-timeout:600000}")
    private long idleTimeout;

    @Value("${postgres.datasource.hikari.max-lifetime:1800000}")
    private long maxLifetime;

    /**
     * Creates PostgreSQL DataSource bean with HikariCP connection pooling
     * HikariCP provides high performance connection pooling
     */
    @Bean(name = "postgresDataSource")
    public DataSource postgresDataSource() {
        log.info("Initializing PostgreSQL DataSource: {}", postgresUrl);

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(postgresUrl);
        config.setUsername(postgresUsername);
        config.setPassword(postgresPassword);
        config.setDriverClassName(postgresDriverClassName);
        config.setMaximumPoolSize(maximumPoolSize);
        config.setMinimumIdle(minimumIdle);
        config.setConnectionTimeout(connectionTimeout);
        config.setIdleTimeout(idleTimeout);
        config.setMaxLifetime(maxLifetime);
        config.setAutoCommit(true);
        config.setPoolName("PostgresTestPool");

        HikariDataSource dataSource = new HikariDataSource(config);
        log.info("PostgreSQL DataSource initialized successfully");
        return dataSource;
    }

    /**
     * Test method to verify PostgreSQL connection
     */
    public void testConnection() throws Exception {
        try (var connection = postgresDataSource().getConnection()) {
            var statement = connection.createStatement();
            var resultSet = statement.executeQuery("SELECT 1");
            if (resultSet.next()) {
                log.info("PostgreSQL connection test: SUCCESS");
            }
        } catch (Exception e) {
            log.error("PostgreSQL connection test: FAILED", e);
            throw e;
        }
    }
}