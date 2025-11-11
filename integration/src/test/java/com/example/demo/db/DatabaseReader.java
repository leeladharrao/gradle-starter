package com.example.demo.db;

import com.example.demo.utils.ConfigReader;

import java.sql.*;
import java.util.*;
import java.util.logging.Logger;

/**
 * Utility class for reading data from PostgreSQL and DB2 databases.
 * This class provides methods to execute queries and retrieve results.
 */
public class DatabaseReader {
    private static final Logger logger = Logger.getLogger(DatabaseReader.class.getName());
    
    private Connection postgresConnection;
    private Connection db2Connection;
    
    /**
     * Gets or creates a PostgreSQL connection
     * 
     * @return PostgreSQL connection
     * @throws SQLException if connection fails
     */
    private Connection getPostgresConnection() throws SQLException {
        if (postgresConnection == null || postgresConnection.isClosed()) {
            try {
                Class.forName(ConfigReader.getPostgresDriver());
                postgresConnection = DriverManager.getConnection(
                    ConfigReader.getPostgresUrl(),
                    ConfigReader.getPostgresUsername(),
                    ConfigReader.getPostgresPassword()
                );
                logger.info("PostgreSQL connection established");
            } catch (ClassNotFoundException e) {
                logger.severe("PostgreSQL driver not found: " + e.getMessage());
                throw new SQLException("PostgreSQL driver not found", e);
            }
        }
        return postgresConnection;
    }
    
    /**
     * Gets or creates a DB2 connection
     * 
     * @return DB2 connection
     * @throws SQLException if connection fails
     */
    private Connection getDb2Connection() throws SQLException {
        if (db2Connection == null || db2Connection.isClosed()) {
            try {
                Class.forName(ConfigReader.getDb2Driver());
                db2Connection = DriverManager.getConnection(
                    ConfigReader.getDb2Url(),
                    ConfigReader.getDb2Username(),
                    ConfigReader.getDb2Password()
                );
                logger.info("DB2 connection established");
            } catch (ClassNotFoundException e) {
                logger.severe("DB2 driver not found: " + e.getMessage());
                throw new SQLException("DB2 driver not found", e);
            }
        }
        return db2Connection;
    }
    
    /**
     * Executes a query on PostgreSQL and returns the result as a list of maps
     * 
     * @param query the SQL query to execute
     * @param parameters optional query parameters
     * @return List of maps where each map represents a row with column names as keys
     * @throws SQLException if query execution fails
     */
    public List<Map<String, Object>> queryPostgres(String query, Object... parameters) throws SQLException {
        logger.info("Executing PostgreSQL query: " + query);
        try (Connection conn = getPostgresConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            // Set parameters if provided
            for (int i = 0; i < parameters.length; i++) {
                stmt.setObject(i + 1, parameters[i]);
            }
            
            List<Map<String, Object>> results = new ArrayList<>();
            try (ResultSet rs = stmt.executeQuery()) {
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();
                
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    for (int i = 1; i <= columnCount; i++) {
                        String columnName = metaData.getColumnName(i);
                        Object value = rs.getObject(i);
                        row.put(columnName, value);
                    }
                    results.add(row);
                }
            }
            logger.info("PostgreSQL query returned " + results.size() + " rows");
            return results;
        }
    }
    
    /**
     * Executes a query on DB2 and returns the result as a list of maps
     * 
     * @param query the SQL query to execute
     * @param parameters optional query parameters
     * @return List of maps where each map represents a row with column names as keys
     * @throws SQLException if query execution fails
     */
    public List<Map<String, Object>> queryDb2(String query, Object... parameters) throws SQLException {
        logger.info("Executing DB2 query: " + query);
        try (Connection conn = getDb2Connection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            // Set parameters if provided
            for (int i = 0; i < parameters.length; i++) {
                stmt.setObject(i + 1, parameters[i]);
            }
            
            List<Map<String, Object>> results = new ArrayList<>();
            try (ResultSet rs = stmt.executeQuery()) {
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();
                
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    for (int i = 1; i <= columnCount; i++) {
                        String columnName = metaData.getColumnName(i);
                        Object value = rs.getObject(i);
                        row.put(columnName, value);
                    }
                    results.add(row);
                }
            }
            logger.info("DB2 query returned " + results.size() + " rows");
            return results;
        }
    }
    
    /**
     * Gets account and segment ID from PostgreSQL
     * 
     * @return Map containing account_id and segment_id, or null if not found
     * @throws SQLException if query fails
     */
    public Map<String, Object> getAccountAndSegment() throws SQLException {
        String query = ConfigReader.getPostgresQueryAccountSegment();
        List<Map<String, Object>> results = queryPostgres(query);
        if (results.isEmpty()) {
            logger.warning("No account and segment found in PostgreSQL");
            return null;
        }
        return results.get(0);
    }
    
    /**
     * Gets mapping data from PostgreSQL for a given account ID
     * 
     * @param accountId the account ID
     * @return List of mapping data rows
     * @throws SQLException if query fails
     */
    public List<Map<String, Object>> getMappingData(String accountId) throws SQLException {
        String query = ConfigReader.getPostgresQueryMappingData();
        return queryPostgres(query, accountId);
    }
    
    /**
     * Gets target user data from DB2 by ID
     * 
     * @param userId the user ID (e.g., TEST_001)
     * @return List of target user rows
     * @throws SQLException if query fails
     */
    public List<Map<String, Object>> getTargetUser(String userId) throws SQLException {
        String query = ConfigReader.getDb2QueryTargetUsers();
        return queryDb2(query, userId);
    }
    
    /**
     * Closes all database connections
     */
    public void closeConnections() {
        try {
            if (postgresConnection != null && !postgresConnection.isClosed()) {
                postgresConnection.close();
                logger.info("PostgreSQL connection closed");
            }
        } catch (SQLException e) {
            logger.warning("Error closing PostgreSQL connection: " + e.getMessage());
        }
        
        try {
            if (db2Connection != null && !db2Connection.isClosed()) {
                db2Connection.close();
                logger.info("DB2 connection closed");
            }
        } catch (SQLException e) {
            logger.warning("Error closing DB2 connection: " + e.getMessage());
        }
    }
}

