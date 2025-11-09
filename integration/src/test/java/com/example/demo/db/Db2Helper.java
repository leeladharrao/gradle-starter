package com.example.demo.db;

import com.example.demo.config.IntegrationProperties;
import org.awaitility.Awaitility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Helper utility for validating results in DB2.
 *
 * This polls the DB2 table for a given accountId until a tppId is found or timeout occurs.
 */
@Component
public class Db2Helper {

    private static final Logger log = LoggerFactory.getLogger(Db2Helper.class);

    private final JdbcTemplate db2JdbcTemplate;
    private final IntegrationProperties props;

    public Db2Helper(@Qualifier("db2JdbcTemplate") JdbcTemplate db2JdbcTemplate,
                     IntegrationProperties props) {
        this.db2JdbcTemplate = db2JdbcTemplate;
        this.props = props;
    }

    /**
     * Waits for the application to update DB2 with a TPP ID for the given accountId.
     *
     * @param accountId the account to check
     * @param timeoutSeconds how long to wait
     * @return the found TPP ID, or null if not found in time
     */
    public String waitForAccountLink(String accountId, long timeoutSeconds) {
        log.info("Polling DB2 for account linkage [accountId={}]", accountId);

        return Awaitility.await()
                .atMost(Duration.ofSeconds(timeoutSeconds))
                .pollInterval(props.getPollIntervalMillis(), TimeUnit.MILLISECONDS)
                .ignoreExceptions()
                .until(() -> {
                    String tppId = fetchTppId(accountId);
                    if (tppId != null && !tppId.isBlank()) {
                        log.info("Found TPP ID [{}] for account [{}]", tppId, accountId);
                        return tppId;
                    }
                    return null;
                }, tppId -> tppId != null);
    }

    /**
     * Executes a simple read query to fetch the tppId for an account.
     */
    private String fetchTppId(String accountId) {
        try {
            return db2JdbcTemplate.query(
                    props.getDb2ValidationQuery(),
                    ps -> ps.setString(1, accountId),
                    rs -> rs.next() ? rs.getString("tpp_id") : null
            );
        } catch (Exception e) {
            log.debug("DB2 query failed or not yet updated: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Validate a query against expected data.
     * 
     * @param query SQL query to execute
     * @param expectedData Map of expected column values (keys are column names in uppercase)
     * @return true if validation passes, false otherwise
     */
    public boolean validateQuery(String query, Map<String, String> expectedData) {
        try {
            log.info("Executing validation query: {}", query);
            
            java.util.List<java.util.Map<String, Object>> results = db2JdbcTemplate.queryForList(query);
            
            if (results.isEmpty()) {
                log.warn("No records found in DB2 for query: {}", query);
                return false;
            }
            
            // Validate that at least one result matches expected data
            boolean foundMatch = false;
            for (java.util.Map<String, Object> row : results) {
                boolean rowMatches = true;
                
                // Check each expected field (convert keys to uppercase for DB2 column names)
                for (java.util.Map.Entry<String, String> expectedEntry : expectedData.entrySet()) {
                    String columnName = expectedEntry.getKey().toUpperCase();
                    String expectedValue = expectedEntry.getValue();
                    
                    // Skip validation for fields that are not database columns
                    if (isDatabaseColumn(columnName) && row.containsKey(columnName)) {
                        Object actualValue = row.get(columnName);
                        String actualValueStr = actualValue != null ? actualValue.toString() : null;
                        
                        if (!expectedValue.equals(actualValueStr)) {
                            log.debug("Value mismatch for column {}: expected {}, got {}", 
                                columnName, expectedValue, actualValueStr);
                            rowMatches = false;
                            break;
                        }
                    }
                }
                
                if (rowMatches) {
                    foundMatch = true;
                    break;
                }
            }
            
            if (!foundMatch) {
                log.warn("No matching record found in DB2. Query: {}, Expected data: {}, Results: {}", 
                    query, expectedData, results);
                return false;
            }
            
            log.info("✅ DB2 validation passed");
            return true;
        } catch (Exception e) {
            log.error("DB2 validation failed for query: {}", query, e);
            return false;
        }
    }
    
    private boolean isDatabaseColumn(String columnName) {
        // Common database column patterns - adjust based on your schema
        String[] dbColumns = {"TARGETID", "TARGETNAME", "MYID", "MYNAME", "SEGMENT", "SEGMENTNAME", 
            "MAPID", "MAPNAME", "ID", "NAME", "ACCOUNT_ID", "TPP_ID"};
        for (String col : dbColumns) {
            if (columnName.equals(col)) {
                return true;
            }
        }
        return false;
    }
}
