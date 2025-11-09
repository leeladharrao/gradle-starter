package com.example.demo.repository;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * PostgreSQL Repository
 * Data access layer for PostgreSQL database operations
 * Follows Spring Boot repository pattern
 */
@Repository
public class PostgreSQLRepository {

    private final DataSource postgresDataSource;

    public PostgreSQLRepository(@Qualifier("postgresDataSource") DataSource postgresDataSource) {
        this.postgresDataSource = postgresDataSource;
    }

    /**
     * Get account data by account ID
     */
    public Map<String, Object> getAccountById(String accountId) throws SQLException {
        String sql = "SELECT account_id, account_name, email, segment_id FROM accounts WHERE account_id = ?";
        return executeQuery(sql, accountId);
    }

    /**
     * Get segment data by segment ID
     */
    public Map<String, Object> getSegmentById(String segmentId) throws SQLException {
        String sql = "SELECT segment_id, segment_name, segment_code FROM segments WHERE segment_id = ?";
        return executeQuery(sql, segmentId);
    }

    /**
     * Get account with segment mapping data
     */
    public Map<String, Object> getAccountWithSegmentMapping(String accountId) throws SQLException {
        String sql = "SELECT a.account_id, a.account_name, a.email, a.segment_id, " +
                     "s.segment_name, s.segment_code " +
                     "FROM accounts a " +
                     "LEFT JOIN segments s ON a.segment_id = s.segment_id " +
                     "WHERE a.account_id = ?";
        return executeQuery(sql, accountId);
    }

    /**
     * Get account or segment ID for test
     */
    public Map<String, Object> getAccountOrSegmentId(String testId) throws SQLException {
        // Try to get account first
        Map<String, Object> accountData = getAccountById(testId);
        if (accountData != null && !accountData.isEmpty()) {
            return accountData;
        }
        
        // If not found, try segment
        Map<String, Object> segmentData = getSegmentById(testId);
        if (segmentData != null && !segmentData.isEmpty()) {
            return segmentData;
        }
        
        throw new SQLException("No account or segment found with ID: " + testId);
    }

    /**
     * Execute a query and return first row as Map
     */
    private Map<String, Object> executeQuery(String sql, String id) throws SQLException {
        try (Connection conn = postgresDataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    int columnCount = rs.getMetaData().getColumnCount();
                    for (int i = 1; i <= columnCount; i++) {
                        String columnName = rs.getMetaData().getColumnName(i);
                        Object value = rs.getObject(i);
                        row.put(columnName, value);
                    }
                    return row;
                }
            }
        }
        return new HashMap<>();
    }

    /**
     * Get additional mapping data for verification
     */
    public Map<String, Object> getMappingData(String accountId) throws SQLException {
        return getAccountWithSegmentMapping(accountId);
    }
}

