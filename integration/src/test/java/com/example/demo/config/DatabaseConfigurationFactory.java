package com.example.demo.config;

import com.example.demo.connectors.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class DatabaseConfigurationFactory {

    @Bean
    @ConditionalOnProperty(name = "application-name.db.mode", havingValue = "real")
    public IPostgresConnector postgresConnectorReal(JdbcTemplate postgresJdbcTemplate) {
        return new PostgresConnector(postgresJdbcTemplate);
    }

    @Bean
    @ConditionalOnProperty(name = "application-name.db.mode", havingValue = "h2")
    public IPostgresConnector postgresConnectorH2(JdbcTemplate h2JdbcTemplate) {
        return new PostgresH2Connector(h2JdbcTemplate);
    }

    @Bean
    @ConditionalOnProperty(name = "application-name.db.mode", havingValue = "real")
    public IDatabase2Connector database2ConnectorReal(JdbcTemplate db2JdbcTemplate) {
        return new Database2Connector(db2JdbcTemplate);
    }

    @Bean
    @ConditionalOnProperty(name = "application-name.db.mode", havingValue = "h2")
    public IDatabase2Connector database2ConnectorH2(JdbcTemplate h2JdbcTemplate) {
        return new Database2H2Connector(h2JdbcTemplate);
    }
}
