package com.example.demo.client;

import com.example.demo.config.ConfigProvider;
import com.example.demo.constants.ApplicationConstants;
import com.example.demo.constants.DatabaseConstants;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.*;

/**
 * DB2 database client for integration tests
 * Handles connection pooling and query execution
 */
public class DB2Client {
    private static final Logger logger = LoggerFactory.getLogger(DB2Client.class);
    private static DB2Client instance;
    private HikariDataSource dataSource;

    private DB2Client() {
        initializeDataSource();
    }

    public static synchronized DB2Client getInstance() {
        if (instance == null) {
            instance = new DB2Client();
        }
        return instance;
    }

    private void initializeDataSource() {
        ConfigProvider config = ConfigProvider.getInstance();

        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl(String.format(ApplicationConstants.JDBC_URL_TEMPLATE_DB2,
                config.getDb2Host(),
                config.getDb2Port(),
                config.getDb2Database()));
        hikariConfig.setUsername(config.getDb2User());
        hikariConfig.setPassword(config.getDb2Password());
        hikariConfig.setMaximumPoolSize(config.getDb2MaxPoolSize());
        hikariConfig.setMinimumIdle(ApplicationConstants.CONNECTION_POOL_MIN_IDLE_DEFAULT);
        hikariConfig.setConnectionTimeout(config.getDb2ConnectionTimeout());
        hikariConfig.setIdleTimeout(ApplicationConstants.CONNECTION_POOL_IDLE_TIMEOUT_DEFAULT_MS);
        hikariConfig.setMaxLifetime(ApplicationConstants.CONNECTION_POOL_MAX_LIFETIME_DEFAULT_MS);
        hikariConfig.setDriverClassName(ApplicationConstants.JDBC_DRIVER_DB2);

        this.dataSource = new HikariDataSource(hikariConfig);
        logger.info("DB2 connection pool initialized");
    }

    /**
     * Execute a SELECT query and return results as a list of maps
     */
    public List<Map<String, Object>> executeQuery(String sql, Object... params) {
        List<Map<String, Object>> results = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            setParameters(stmt, params);

            try (ResultSet rs = stmt.executeQuery()) {
                ResultSetMetaData metadata = rs.getMetaData();
                int columnCount = metadata.getColumnCount();

                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= columnCount; i++) {
                        row.put(metadata.getColumnName(i), rs.getObject(i));
                    }
                    results.add(row);
                }
            }

            logger.debug("Query executed: {} - returned {} rows", sql, results.size());
        } catch (SQLException e) {
            logger.error("Error executing query: {}", sql, e);
            throw new RuntimeException("Database query failed", e);
        }

        return results;
    }

    /**
     * Execute a query and return a single result
     */
    public Map<String, Object> executeQuerySingle(String sql, Object... params) {
        List<Map<String, Object>> results = executeQuery(sql, params);
        return results.isEmpty() ? null : results.get(0);
    }

    /**
     * Execute a query and return a single column value
     */
    public Object queryValue(String sql, Object... params) {
        Map<String, Object> result = executeQuerySingle(sql, params);
        if (result != null && !result.isEmpty()) {
            return result.values().iterator().next();
        }
        return null;
    }

    /**
     * Execute an INSERT, UPDATE, or DELETE query
     */
    public int executeUpdate(String sql, Object... params) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            setParameters(stmt, params);
            int rowsAffected = stmt.executeUpdate();
            logger.debug("Update executed: {} - affected {} rows", sql, rowsAffected);
            return rowsAffected;
        } catch (SQLException e) {
            logger.error("Error executing update: {}", sql, e);
            throw new RuntimeException("Database update failed", e);
        }
    }

    /**
     * Query target_users table by ID
     */
    public Map<String, Object> getTargetUserById(String userId) {
        return executeQuerySingle(DatabaseConstants.QUERY_SELECT_TARGET_USER_BY_ID, userId);
    }

    /**
     * Get all target users
     */
    public List<Map<String, Object>> getAllTargetUsers() {
        return executeQuery(DatabaseConstants.QUERY_SELECT_ALL_TARGET_USERS);
    }

    /**
     * Check if target user exists
     */
    public boolean targetUserExists(String userId) {
        Object result = queryValue(DatabaseConstants.QUERY_CHECK_TARGET_USER_EXISTS, userId);
        return result != null;
    }

    /**
     * Get target user data for verification
     */
    public Map<String, Object> getTargetUserData(String userId) {
        return getTargetUserById(userId);
    }

    /**
     * Clean up test data
     */
    public void deleteTestData(String idPrefix) {
        executeUpdate(DatabaseConstants.QUERY_DELETE_TARGET_USERS_BY_PREFIX, idPrefix + "%");
        logger.info("Test data cleaned up from {}", DatabaseConstants.TABLE_TARGET_USERS);
    }

    /**
     * Get row count from target_users
     */
    public int getTargetUsersCount() {
        Object result = queryValue(DatabaseConstants.QUERY_COUNT_TARGET_USERS);
        return result != null ? ((Number) result).intValue() : 0;
    }

    /**
     * Close the connection pool
     */
    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            logger.info("DB2 connection pool closed");
        }
    }

    /**
     * Helper method to set prepared statement parameters
     */
    private void setParameters(PreparedStatement stmt, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            stmt.setObject(i + 1, params[i]);
        }
    }
}