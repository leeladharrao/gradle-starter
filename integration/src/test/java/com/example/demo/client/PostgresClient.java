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
 * PostgreSQL database client for integration tests
 * Handles connection pooling and query execution
 */
public class PostgresClient {
    private static final Logger logger = LoggerFactory.getLogger(PostgresClient.class);
    private static PostgresClient instance;
    private HikariDataSource dataSource;

    private PostgresClient() {
        initializeDataSource();
    }

    public static synchronized PostgresClient getInstance() {
        if (instance == null) {
            instance = new PostgresClient();
        }
        return instance;
    }

    private void initializeDataSource() {
        ConfigProvider config = ConfigProvider.getInstance();

        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl(String.format(ApplicationConstants.JDBC_URL_TEMPLATE_POSTGRES,
                config.getPostgresHost(),
                config.getPostgresPort(),
                config.getPostgresDatabase()));
        hikariConfig.setUsername(config.getPostgresUser());
        hikariConfig.setPassword(config.getPostgresPassword());
        hikariConfig.setMaximumPoolSize(config.getPostgresMaxPoolSize());
        hikariConfig.setMinimumIdle(ApplicationConstants.CONNECTION_POOL_MIN_IDLE_DEFAULT);
        hikariConfig.setConnectionTimeout(config.getPostgresConnectionTimeout());
        hikariConfig.setIdleTimeout(ApplicationConstants.CONNECTION_POOL_IDLE_TIMEOUT_DEFAULT_MS);
        hikariConfig.setMaxLifetime(ApplicationConstants.CONNECTION_POOL_MAX_LIFETIME_DEFAULT_MS);
        hikariConfig.setDriverClassName(ApplicationConstants.JDBC_DRIVER_POSTGRES);

        this.dataSource = new HikariDataSource(hikariConfig);
        logger.info("PostgreSQL connection pool initialized");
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

}



public List<ArrayList<String>> readDatabaseData(String query) throws SQLException {
    List<ArrayList<String>> list = new ArrayList<>();
//
//    String username -""
//    String password = "":
//    String market = FileReaderManager.getInstance().getConfigReader().getConfigValue("market");
//
//    if ("TH".equalsIgnoreCase(market)) {
//        username - FileReaderManager.getInstonce().getConfigReader().getConfigValue("sqlUser");
//        password - System.getenv(FilcReaderManager.getInstance().getConfigReader().getConfigValue("sqlPad"));
//        Assert.assertTrue("Check or set SQL password for TH Cloud env", password != null);
//    } else {
//        username = System.getProperty("sqlUser");
//        password = System.getProperty("sqlPwd");
//
//        String sqlAuthentication -(username = w null) ?";integratedSecurity=true;"
//:";userm" + username + ";password=" + password + ";";
//
//        String url = FileReaderManager.getInstance().getConfigReader()
//                - getConfigValue(Constants.Configuration.DB_ENTERPRISE_URL)
//                + "; databaseName="
//                + Filefenderttanmger.getInstance().getConfigReader()
//                .getConfigValue(Constants.Configuration.DB_ENTERPRISE_NAME)
//                + sqlAuthentication + "trustServerCertificate=true;";
//        ger.LogMessoge(url);
//        1 / Object of Connection from the Database
//        try (Connection conn -DriverManager.getConnection(url)){
//            conn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
//            77 txecute a query
//            try (PreparedStatement ps -conn.prepareStatement(query)){
//                try (Resultset resultset = ps.executeQuery()) {
//                    uflle(resultset, next()) {
//                        rwysist<string> array = new ArrayList<>();
//                        fer( int 1 = 1 j i <e resultset.getitetaData().getColumnCount():1++) <
//                        array.add(resultSet.getstring(1));
//                        List.add(array);
//                    }
//                }
//            }
//        } catch(SQLException e){
//            LogManager.LogErrorMessage(e);
//            throw e;
//        }
//        return list;
//    }
//}





//    public String getDealerBunoCodeFromDE(String sqlQuery) {
//        LogManager.LogNessage(Constants.Messages.QUERY_TYPED + sqlQuery);
//        List<ArrayList<String>> rows;
//        String retProgramValue = "";
//        try {
//            rows = sql.readDatabaseData(sqlQuery);
//            Assert.assertTrue("No data available in DB, No Dealer Buno Code", !rows.isEmpty());
//            retProgramValue = rows.get(0).get(0);
//            LogManager.LogMessage("Dealer Buno code retrieved is " + retProgramValue);
//        } catch (Exception e) {
//            LogMianager.LogErrorMessage(e);
//
//            return retProgramValue;
//
//        }
//    }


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
     * Get user/account data by ID
     */
    public Map<String, Object> getUserById(String userId) {
        return executeQuerySingle(DatabaseConstants.QUERY_SELECT_USER_BY_ID, userId);
    }

    /**
     * Get segment mapping data
     */
    public Map<String, Object> getSegmentMapping(String accountId) {
        return executeQuerySingle(DatabaseConstants.QUERY_SELECT_SEGMENT_MAPPING, accountId);
    }

    /**
     * Get account segment mapping data
     */
    public Map<String, Object> getAccountSegmentMapping(String accountId) {
        return executeQuerySingle(DatabaseConstants.QUERY_SELECT_ACCOUNT_SEGMENT_MAPPING, accountId);
    }

    /**
     * Get account and segment ID
     */
    public Map<String, Object> getAccountAndSegment() {
        return executeQuerySingle(DatabaseConstants.QUERY_SELECT_ACCOUNT_AND_SEGMENT);
    }

    /**
     * Get all mapping data for reference
     */
    public List<Map<String, Object>> getMappingData(String mappingType) {
        return executeQuery(DatabaseConstants.QUERY_SELECT_MAPPINGS_BY_TYPE, mappingType);
    }

    /**
     * Check if a record exists
     */
    public boolean recordExists(String table, String idColumn, String idValue) {
        String sql = "SELECT 1 FROM " + table + " WHERE " + idColumn + " = ? LIMIT 1";
        Object result = queryValue(sql, idValue);
        return result != null;
    }

    /**
     * Check if user exists
     */
    public boolean userExists(String userId) {
        Object result = queryValue(DatabaseConstants.QUERY_CHECK_USER_EXISTS, userId);
        return result != null;
    }

    /**
     * Clean up test data from users table
     */
    public void deleteTestData(String table, String idColumn, String idPrefix) {
        if (DatabaseConstants.TABLE_USERS.equals(table) && DatabaseConstants.COL_USER_ID.equals(idColumn)) {
            executeUpdate(DatabaseConstants.QUERY_DELETE_USERS_BY_PREFIX, idPrefix + "%");
            logger.info("Test data cleaned up from {}", table);
        } else if (DatabaseConstants.TABLE_ACCOUNT_SEGMENTS.equals(table) && DatabaseConstants.COL_ACCOUNT_ID.equals(idColumn)) {
            executeUpdate(DatabaseConstants.QUERY_DELETE_ACCOUNT_SEGMENTS_BY_PREFIX, idPrefix + "%");
            logger.info("Test data cleaned up from {}", table);
        } else {
            // Generic cleanup for other tables
            String sql = "DELETE FROM " + table + " WHERE " + idColumn + " LIKE ?";
            executeUpdate(sql, idPrefix + "%");
            logger.info("Test data cleaned up from {}", table);
        }
    }

    /**
     * Close the connection pool
     */
    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            logger.info("PostgreSQL connection pool closed");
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