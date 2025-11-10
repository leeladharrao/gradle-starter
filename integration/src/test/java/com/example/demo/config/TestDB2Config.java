package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import javax.sql.DataSource;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;

/**
 * Configuration for DB2 test database connection
 * Creates a DataSource bean for accessing test DB2 database
 */
@Configuration
@Profile("test")
@Slf4j
public class TestDB2Config {

    @Value("${db2.datasource.url}")
    private String db2Url;

    @Value("${db2.datasource.username}")
    private String db2Username;

    @Value("${db2.datasource.password}")
    private String db2Password;

    @Value("${db2.datasource.driver-class-name}")
    private String db2DriverClassName;

    @Value("${db2.datasource.hikari.maximum-pool-size:5}")
    private int maximumPoolSize;

    @Value("${db2.datasource.hikari.minimum-idle:2}")
    private int minimumIdle;

    @Value("${db2.datasource.hikari.connection-timeout:30000}")
    private long connectionTimeout;

    @Value("${db2.datasource.hikari.idle-timeout:600000}")
    private long idleTimeout;

    @Value("${db2.datasource.hikari.max-lifetime:1800000}")
    private long maxLifetime;

    /**
     * Creates DB2 DataSource bean with HikariCP connection pooling
     * HikariCP provides high performance connection pooling for DB2
     */
    @Bean(name = "db2DataSource")
    public DataSource db2DataSource() {
        log.info("Initializing DB2 DataSource: {}", db2Url);

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(db2Url);
        config.setUsername(db2Username);
        config.setPassword(db2Password);
        config.setDriverClassName(db2DriverClassName);
        config.setMaximumPoolSize(maximumPoolSize);
        config.setMinimumIdle(minimumIdle);
        config.setConnectionTimeout(connectionTimeout);
        config.setIdleTimeout(idleTimeout);
        config.setMaxLifetime(maxLifetime);
        config.setAutoCommit(true);
        config.setPoolName("DB2TestPool");

        HikariDataSource dataSource = new HikariDataSource(config);
        log.info("DB2 DataSource initialized successfully");
        return dataSource;
    }

    /**
     * Test method to verify DB2 connection
     */
    public void testConnection() throws Exception {
        try (var connection = db2DataSource().getConnection()) {
            var statement = connection.createStatement();
            var resultSet = statement.executeQuery("SELECT 1 FROM SYSIBM.SYSDUMMY1");
            if (resultSet.next()) {
                log.info("DB2 connection test: SUCCESS");
            }
        } catch (Exception e) {
            log.error("DB2 connection test: FAILED", e);
            throw e;
        }
    }
}