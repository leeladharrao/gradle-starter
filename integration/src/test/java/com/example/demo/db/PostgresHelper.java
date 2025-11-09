package com.example.demo.db;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Helper utility to fetch test data from Postgres.
 *
 * This class is read-only and used to retrieve account and segment details
 * required for publishing Kafka events during integration tests.
 */
@Component
public class PostgresHelper {

    private static final Logger log = LoggerFactory.getLogger(PostgresHelper.class);

    private final JdbcTemplate postgresJdbcTemplate;

    public PostgresHelper(@Qualifier("postgresJdbcTemplate") JdbcTemplate postgresJdbcTemplate) {
        this.postgresJdbcTemplate = postgresJdbcTemplate;
    }

    /**
     * Executes a query to fetch an eligible account and segment.
     *
     * @param query SQL query defined in integration properties
     * @return Map containing account_id, segment_id, and segment_name
     */
    public Map<String, String> fetchActiveAccount(String query) {
        log.info("Fetching active account from Postgres...");

        return postgresJdbcTemplate.query(query, rs -> {
            if (rs.next()) {
                Map<String, String> result = new HashMap<>();
                result.put("account_id", rs.getString("account_id"));
                result.put("segment_id", rs.getString("segment_id"));
                result.put("segment_name", rs.getString("segment_name"));
                log.info("Fetched account: {}, segment: {} ({})",
                        result.get("account_id"),
                        result.get("segment_id"),
                        result.get("segment_name"));
                return result;
            } else {
                throw new IllegalStateException("No eligible account found in Postgres.");
            }
        });
    }
}
