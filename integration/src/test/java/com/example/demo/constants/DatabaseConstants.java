package com.example.demo.constants;

/**
 * Database-related constants
 * Contains table names, column names, and query templates for PostgreSQL and DB2
 */
public final class DatabaseConstants {

    private DatabaseConstants() {
        // Utility class - prevent instantiation
    }

    // ========== PostgreSQL Tables ==========
    public static final String TABLE_USERS = "users";
    public static final String TABLE_ACCOUNT_SEGMENTS = "account_segments";
    public static final String TABLE_ACCOUNT_SEGMENT_MAPPING = "account_segment_mapping";
    public static final String TABLE_MAPPINGS = "mappings";
    public static final String TABLE_ACCOUNTS = "accounts";

    // ========== PostgreSQL Columns ==========
    // Users table columns
    public static final String COL_USER_ID = "id";
    public static final String COL_USER_NAME = "name";
    public static final String COL_USER_EMAIL = "email";
    public static final String COL_USER_STATUS = "status";
    public static final String COL_USER_CREATED_AT = "created_at";
    public static final String COL_USER_UPDATED_AT = "updated_at";

    // Account segments table columns
    public static final String COL_ACCOUNT_ID = "account_id";
    public static final String COL_SEGMENT_ID = "segment_id";
    public static final String COL_SEGMENT = "segment";
    public static final String COL_SEGMENT_RANK = "segment_rank";
    public static final String COL_EFFECTIVE_DATE = "effective_date";
    public static final String COL_EXPIRY_DATE = "expiry_date";

    // Account segment mapping table columns
    public static final String COL_MAP_ID = "map_id";
    public static final String COL_MAP_NAME = "map_name";
    public static final String COL_MAPPING_TYPE = "mapping_type";

    // Accounts table columns
    public static final String COL_ACCOUNT_STATUS = "status";

    // ========== DB2 Tables ==========
    public static final String TABLE_TARGET_USERS = "target_users";

    // ========== DB2 Columns ==========
    // Target users table columns
    public static final String COL_TARGET_USER_ID = "id";
    public static final String COL_TARGET_ACCOUNT_ID = "account_id";
    public static final String COL_TARGET_SEGMENT_ID = "segment_id";
    public static final String COL_TARGET_USER_NAME = "name";
    public static final String COL_TARGET_USER_STATUS = "status";
    public static final String COL_TARGET_CREATED_AT = "created_at";
    public static final String COL_TARGET_UPDATED_AT = "updated_at";

    // ========== PostgreSQL Queries ==========
    // User queries
    public static final String QUERY_SELECT_USER_BY_ID = "SELECT * FROM " + TABLE_USERS + " WHERE " + COL_USER_ID + " = ?";
    public static final String QUERY_SELECT_ALL_USERS = "SELECT * FROM " + TABLE_USERS;
    public static final String QUERY_COUNT_USERS = "SELECT COUNT(*) as count FROM " + TABLE_USERS + " WHERE " + COL_USER_ID + " LIKE ?";
    public static final String QUERY_CHECK_USER_EXISTS = "SELECT 1 FROM " + TABLE_USERS + " WHERE " + COL_USER_ID + " = ? LIMIT 1";

    // Account queries
    public static final String QUERY_SELECT_ACCOUNT_AND_SEGMENT = 
            "SELECT " + COL_ACCOUNT_ID + ", " + COL_SEGMENT_ID + 
            " FROM " + TABLE_ACCOUNTS + 
            " WHERE " + COL_ACCOUNT_STATUS + " = 'ACTIVE' LIMIT 1";

    // Segment mapping queries
    public static final String QUERY_SELECT_SEGMENT_MAPPING = 
            "SELECT * FROM " + TABLE_ACCOUNT_SEGMENTS + " WHERE " + COL_ACCOUNT_ID + " = ?";
    public static final String QUERY_SELECT_ACCOUNT_SEGMENT_MAPPING = 
            "SELECT * FROM " + TABLE_ACCOUNT_SEGMENT_MAPPING + " WHERE " + COL_ACCOUNT_ID + " = ?";
    public static final String QUERY_SELECT_MAPPINGS_BY_TYPE = 
            "SELECT * FROM " + TABLE_MAPPINGS + " WHERE " + COL_MAPPING_TYPE + " = ?";

    // Insert queries
    public static final String QUERY_INSERT_USER = 
            "INSERT INTO " + TABLE_USERS + 
            " (" + COL_USER_ID + ", " + COL_USER_NAME + ", " + COL_USER_EMAIL + ", " + COL_USER_STATUS + ", " + COL_USER_CREATED_AT + ") " +
            "VALUES (?, ?, ?, ?, ?)";

    public static final String QUERY_INSERT_ACCOUNT_SEGMENT = 
            "INSERT INTO " + TABLE_ACCOUNT_SEGMENTS + 
            " (" + COL_ACCOUNT_ID + ", " + COL_SEGMENT + ", " + COL_SEGMENT_RANK + ", " + COL_EFFECTIVE_DATE + ") " +
            "VALUES (?, ?, ?, ?)";

    // Delete queries
    public static final String QUERY_DELETE_USER_BY_ID = 
            "DELETE FROM " + TABLE_USERS + " WHERE " + COL_USER_ID + " = ?";
    public static final String QUERY_DELETE_USERS_BY_PREFIX = 
            "DELETE FROM " + TABLE_USERS + " WHERE " + COL_USER_ID + " LIKE ?";
    public static final String QUERY_DELETE_ACCOUNT_SEGMENTS_BY_PREFIX = 
            "DELETE FROM " + TABLE_ACCOUNT_SEGMENTS + " WHERE " + COL_ACCOUNT_ID + " LIKE ?";

    // ========== DB2 Queries ==========
    // Target user queries
    public static final String QUERY_SELECT_TARGET_USER_BY_ID = 
            "SELECT * FROM " + TABLE_TARGET_USERS + " WHERE " + COL_TARGET_USER_ID + " = ?";
    public static final String QUERY_SELECT_ALL_TARGET_USERS = 
            "SELECT * FROM " + TABLE_TARGET_USERS;
    public static final String QUERY_CHECK_TARGET_USER_EXISTS = 
            "SELECT 1 FROM " + TABLE_TARGET_USERS + " WHERE " + COL_TARGET_USER_ID + " = ? FETCH FIRST 1 ROWS ONLY";
    public static final String QUERY_COUNT_TARGET_USERS = 
            "SELECT COUNT(*) FROM " + TABLE_TARGET_USERS;

    // Delete queries
    public static final String QUERY_DELETE_TARGET_USERS_BY_PREFIX = 
            "DELETE FROM " + TABLE_TARGET_USERS + " WHERE " + COL_TARGET_USER_ID + " LIKE ?";

    // ========== Connection Test Queries ==========
    public static final String QUERY_POSTGRES_TEST = "SELECT 1";
    public static final String QUERY_DB2_TEST = "SELECT 1 FROM SYSIBM.SYSDUMMY1";

    // ========== Status Values ==========
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_INACTIVE = "INACTIVE";
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_DELETED = "DELETED";

    // ========== Segment Values ==========
    public static final String SEGMENT_PREMIUM = "PREMIUM";
    public static final String SEGMENT_STANDARD = "STANDARD";
    public static final String SEGMENT_BASIC = "BASIC";

    // ========== Segment Ranks ==========
    public static final int RANK_PREMIUM = 1;
    public static final int RANK_STANDARD = 2;
    public static final int RANK_BASIC = 3;
}

