package com.example.demo.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import javax.sql.DataSource;

/**
 * DB2 DataSource Configuration for BDD Tests
 * Configures the DB2 connection for querying target_users table
 */
@Configuration
@Profile("bdd")
public class Db2Config {

    @Value("${spring.datasource.db2.url}")
    private String db2Url;

    @Value("${spring.datasource.db2.username}")
    private String db2Username;

    @Value("${spring.datasource.db2.password}")
    private String db2Password;

    @Value("${spring.datasource.db2.driver-class-name:com.ibm.db2.jcc.DB2Driver}")
    private String driverClassName;

    @Bean(name = "db2DataSource")
    public DataSource db2DataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(db2Url);
        config.setUsername(db2Username);
        config.setPassword(db2Password);
        config.setDriverClassName(driverClassName);
        config.setMaximumPoolSize(5);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(30000);
        config.setPoolName("DB2TestPool");
        return new HikariDataSource(config);
    }
}
