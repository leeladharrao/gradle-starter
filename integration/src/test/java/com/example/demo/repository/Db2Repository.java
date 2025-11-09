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
 * DB2 Repository
 * Data access layer for DB2 database operations
 * Follows Spring Boot repository pattern
 */
@Repository
public class Db2Repository {

    private final DataSource db2DataSource;

    public Db2Repository(@Qualifier("db2DataSource") DataSource db2DataSource) {
        this.db2DataSource = db2DataSource;
    }

    /**
     * Query target_users table by ID
     */
    public Map<String, Object> queryTargetUsersById(String id) throws SQLException {
        String sql = "SELECT * FROM target_users WHERE id = ?";
        return executeQuery(sql, id);
    }

    /**
     * Query target_users table by account ID
     */
    public Map<String, Object> queryTargetUsersByAccountId(String accountId) throws SQLException {
        String sql = "SELECT * FROM target_users WHERE account_id = ?";
        return executeQuery(sql, accountId);
    }

    /**
     * Poll DB2 for data with retry logic (handles async processing)
     */
    public Map<String, Object> pollTargetUsersById(String id, int maxAttempts, long delayMs) 
            throws SQLException, InterruptedException {
        for (int i = 0; i < maxAttempts; i++) {
            Map<String, Object> result = queryTargetUsersById(id);
            if (result != null && !result.isEmpty()) {
                return result;
            }
            if (i < maxAttempts - 1) {
                Thread.sleep(delayMs);
            }
        }
        return new HashMap<>();
    }

    /**
     * Execute a query and return first row as Map
     */
    private Map<String, Object> executeQuery(String sql, String id) throws SQLException {
        try (Connection conn = db2DataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    int columnCount = rs.getMetaData().getColumnCount();
                    for (int i = 1; i <= columnCount; i++) {
                        String columnName = rs.getMetaData().getColumnName(i).toLowerCase();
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
     * Cleanup test data by ID
     */
    public void cleanupTestData(String id) throws SQLException {
        String sql = "DELETE FROM target_users WHERE id = ?";
        try (Connection conn = db2DataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            stmt.executeUpdate();
        }
    }
}

