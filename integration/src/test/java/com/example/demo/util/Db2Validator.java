package com.example.demo.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.List;
import java.util.Map;

@Component
public class Db2Validator {

    private final JdbcTemplate jdbcTemplate;

    public Db2Validator(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    public boolean validateQuery(String query, Map<String, String> expectedData) {
        try {
            List<Map<String, Object>> results = jdbcTemplate.queryForList(query);
            
            if (results.isEmpty()) {
                throw new AssertionError("No records found in DB2 for query: " + query);
            }
            
            // Validate that at least one result matches expected data
            boolean foundMatch = false;
            for (Map<String, Object> row : results) {
                boolean rowMatches = true;
                
                // Check each expected field (convert keys to uppercase for DB2 column names)
                for (Map.Entry<String, String> expectedEntry : expectedData.entrySet()) {
                    String columnName = expectedEntry.getKey().toUpperCase();
                    String expectedValue = expectedEntry.getValue();
                    
                    // Skip validation for fields that are not database columns
                    // (like eventName, mapid, mapname which might be in payload)
                    if (isDatabaseColumn(columnName) && row.containsKey(columnName)) {
                        Object actualValue = row.get(columnName);
                        String actualValueStr = actualValue != null ? actualValue.toString() : null;
                        
                        if (!expectedValue.equals(actualValueStr)) {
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
                throw new AssertionError(
                    String.format("No matching record found in DB2. Query: %s, Expected data: %s, Results: %s",
                        query, expectedData, results));
            }
            
            return true;
        } catch (AssertionError e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("DB2 validation failed for query: " + query, e);
        }
    }
    
    private boolean isDatabaseColumn(String columnName) {
        // Common database column patterns - adjust based on your schema
        // For now, we'll check for common column names like myid, myname, etc.
        String[] dbColumns = {"myid", "myname", "mapid", "mapname", "ID", "NAME"};
        for (String col : dbColumns) {
            if (columnName.equals(col)) {
                return true;
            }
        }
        return false;
    }

    public List<Map<String, Object>> executeQuery(String query) {
        try {
            return jdbcTemplate.queryForList(query);
        } catch (Exception e) {
            throw new RuntimeException("Failed to execute DB2 query: " + query, e);
        }
    }

    public boolean recordExists(String query) {
        try {
            List<Map<String, Object>> results = jdbcTemplate.queryForList(query);
            return !results.isEmpty();
        } catch (Exception e) {
            throw new RuntimeException("Failed to check if record exists in DB2: " + query, e);
        }
    }
}

