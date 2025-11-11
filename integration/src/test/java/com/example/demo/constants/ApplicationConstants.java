package com.example.demo.constants;

/**
 * Application-wide constants
 * Contains constants for Kafka, test configuration, and other application settings
 */
public final class ApplicationConstants {

    private ApplicationConstants() {
        // Utility class - prevent instantiation
    }

    // ========== Kafka Topics ==========
    public static final String KAFKA_TOPIC_USER_SYNC_EVENTS = "user-sync-events";
    public static final String KAFKA_TOPIC_USER_EVENTS = "user-events";

    // ========== Kafka Headers ==========
    public static final String KAFKA_HEADER_EVENT_NAME = "event-name";
    public static final String KAFKA_HEADER_CONTENT_TYPE = "content-type";
    public static final String KAFKA_HEADER_SOURCE = "source";
    public static final String KAFKA_HEADER_USER_ID = "user-id";
    public static final String KAFKA_HEADER_ACCOUNT_ID = "account-id";
    public static final String KAFKA_HEADER_SEGMENT_ID = "segment-id";
    public static final String KAFKA_HEADER_TIMESTAMP = "timestamp";

    // ========== Kafka Header Values ==========
    public static final String KAFKA_HEADER_VALUE_EVENT_USER_SYNC = "user-sync-event";
    public static final String KAFKA_HEADER_VALUE_CONTENT_TYPE_AVRO = "application/avro";
    public static final String KAFKA_HEADER_VALUE_CONTENT_TYPE_JSON = "application/json";
    public static final String KAFKA_HEADER_VALUE_SOURCE_POSTGRES = "PostgreSQL";
    public static final String KAFKA_HEADER_VALUE_SOURCE_API = "API";

    // ========== Kafka Actions ==========
    public static final String KAFKA_ACTION_SYNC = "SYNC";
    public static final String KAFKA_ACTION_CREATE = "CREATE";
    public static final String KAFKA_ACTION_UPDATE = "UPDATE";
    public static final String KAFKA_ACTION_DELETE = "DELETE";

    // ========== Kafka Sync Types ==========
    public static final String KAFKA_SYNC_TYPE_FULL = "FULL";
    public static final String KAFKA_SYNC_TYPE_INCREMENTAL = "INCREMENTAL";
    public static final String KAFKA_SYNC_TYPE_PARTIAL = "PARTIAL";

    // ========== Test Data Constants ==========
    public static final String TEST_DATA_PREFIX_DEFAULT = "TEST_";
    public static final String TEST_USER_EMAIL_DOMAIN = "@test.com";
    public static final String TEST_USER_NAME_DEFAULT = "Test Account";

    // ========== Test Wait Constants ==========
    public static final long TEST_WAIT_TIMEOUT_DEFAULT_MS = 30000L; // 30 seconds
    public static final long TEST_WAIT_POLL_INTERVAL_DEFAULT_MS = 1000L; // 1 second
    public static final int TEST_WAIT_MAX_RETRIES_DEFAULT = 30;

    // ========== Configuration Keys ==========
    public static final String CONFIG_KEY_POSTGRES_HOST = "postgres.host";
    public static final String CONFIG_KEY_POSTGRES_PORT = "postgres.port";
    public static final String CONFIG_KEY_POSTGRES_DATABASE = "postgres.database";
    public static final String CONFIG_KEY_POSTGRES_USER = "postgres.user";
    public static final String CONFIG_KEY_POSTGRES_PASSWORD = "postgres.password";
    public static final String CONFIG_KEY_POSTGRES_CONNECTION_TIMEOUT = "postgres.connection.timeout";
    public static final String CONFIG_KEY_POSTGRES_MAX_POOL_SIZE = "postgres.max.pool.size";

    public static final String CONFIG_KEY_DB2_HOST = "db2.host";
    public static final String CONFIG_KEY_DB2_PORT = "db2.port";
    public static final String CONFIG_KEY_DB2_DATABASE = "db2.database";
    public static final String CONFIG_KEY_DB2_USER = "db2.user";
    public static final String CONFIG_KEY_DB2_PASSWORD = "db2.password";
    public static final String CONFIG_KEY_DB2_CONNECTION_TIMEOUT = "db2.connection.timeout";
    public static final String CONFIG_KEY_DB2_MAX_POOL_SIZE = "db2.max.pool.size";

    public static final String CONFIG_KEY_KAFKA_BOOTSTRAP_SERVERS = "kafka.bootstrap.servers";
    public static final String CONFIG_KEY_KAFKA_TOPIC_USER_SYNC_EVENTS = "kafka.topic.user-sync-events";
    public static final String CONFIG_KEY_KAFKA_CONSUMER_GROUP = "kafka.consumer.group";
    public static final String CONFIG_KEY_KAFKA_PRODUCER_ACKS = "kafka.producer.acks";
    public static final String CONFIG_KEY_KAFKA_PRODUCER_RETRIES = "kafka.producer.retries";
    public static final String CONFIG_KEY_KAFKA_MAX_POLL_RECORDS = "kafka.max.poll.records";
    public static final String CONFIG_KEY_KAFKA_SESSION_TIMEOUT = "kafka.session.timeout";
    public static final String CONFIG_KEY_KAFKA_REQUEST_TIMEOUT = "kafka.request.timeout";
    public static final String CONFIG_KEY_KAFKA_SCHEMA_REGISTRY_URL = "kafka.schema.registry.url";

    public static final String CONFIG_KEY_TEST_WAIT_TIMEOUT = "test.wait.timeout";
    public static final String CONFIG_KEY_TEST_WAIT_POLL_INTERVAL = "test.wait.poll.interval";
    public static final String CONFIG_KEY_TEST_DATA_PREFIX = "test.data.prefix";
    public static final String CONFIG_KEY_TEST_CLEANUP_ENABLED = "test.cleanup.enabled";
    public static final String CONFIG_KEY_ENVIRONMENT = "environment";

    // ========== Context Keys ==========
    public static final String CONTEXT_KEY_USER_ID = "userId";
    public static final String CONTEXT_KEY_USER_ACCOUNT = "userAccount";
    public static final String CONTEXT_KEY_SEGMENT = "segment";
    public static final String CONTEXT_KEY_SEGMENT_MAPPING = "segmentMapping";
    public static final String CONTEXT_KEY_SEGMENT_MAPPING_DATA = "segmentMappingData";
    public static final String CONTEXT_KEY_POSTGRES_USER_DATA = "postgresUserData";
    public static final String CONTEXT_KEY_POSTGRES_MAPPING_DATA = "postgresMappingData";
    public static final String CONTEXT_KEY_POSTGRES_USER_COUNT = "postgresUserCount";
    public static final String CONTEXT_KEY_CURRENT_USER = "currentUser";
    public static final String CONTEXT_KEY_USERS = "users";
    public static final String CONTEXT_KEY_KAFKA_MESSAGE = "kafkaMessage";
    public static final String CONTEXT_KEY_KAFKA_MESSAGES = "kafkaMessages";
    public static final String CONTEXT_KEY_KAFKA_MESSAGE_JSON = "kafkaMessageJson";
    public static final String CONTEXT_KEY_KAFKA_HEADERS = "kafkaHeaders";
    public static final String CONTEXT_KEY_KAFKA_RECORD_METADATA = "kafkaRecordMetadata";
    public static final String CONTEXT_KEY_KAFKA_ALL_METADATA = "kafkaAllMetadata";
    public static final String CONTEXT_KEY_KAFKA_TOPIC = "kafkaTopic";
    public static final String CONTEXT_KEY_KAFKA_PARTITION = "kafkaPartition";
    public static final String CONTEXT_KEY_KAFKA_OFFSET = "kafkaOffset";
    public static final String CONTEXT_KEY_MESSAGE_COUNT = "messageCount";
    public static final String CONTEXT_KEY_TARGET_USER = "targetUser";
    public static final String CONTEXT_KEY_TARGET_USER_DATA = "targetUserData";

    // ========== JDBC Drivers ==========
    public static final String JDBC_DRIVER_POSTGRES = "org.postgresql.Driver";
    public static final String JDBC_DRIVER_DB2 = "com.ibm.db2.jcc.DB2Driver";

    // ========== JDBC URL Templates ==========
    public static final String JDBC_URL_TEMPLATE_POSTGRES = "jdbc:postgresql://%s:%d/%s";
    public static final String JDBC_URL_TEMPLATE_DB2 = "jdbc:db2://%s:%d/%s";

    // ========== Connection Pool Defaults ==========
    public static final int CONNECTION_POOL_MAX_SIZE_DEFAULT = 10;
    public static final int CONNECTION_POOL_MIN_IDLE_DEFAULT = 2;
    public static final long CONNECTION_POOL_CONNECTION_TIMEOUT_DEFAULT_MS = 30000L; // 30 seconds
    public static final long CONNECTION_POOL_IDLE_TIMEOUT_DEFAULT_MS = 600000L; // 10 minutes
    public static final long CONNECTION_POOL_MAX_LIFETIME_DEFAULT_MS = 1800000L; // 30 minutes

    // ========== Kafka Producer Defaults ==========
    public static final int KAFKA_PRODUCER_LINGER_MS_DEFAULT = 10;
    public static final int KAFKA_PRODUCER_BATCH_SIZE_DEFAULT = 16384;
    public static final int KAFKA_PRODUCER_REQUEST_TIMEOUT_MS_DEFAULT = 60000; // 60 seconds
    public static final String KAFKA_PRODUCER_ACKS_DEFAULT = "all";
    public static final int KAFKA_PRODUCER_RETRIES_DEFAULT = 3;

    // ========== Error Messages ==========
    public static final String ERROR_USER_NOT_FOUND = "User not found: %s";
    public static final String ERROR_SEGMENT_MAPPING_NOT_FOUND = "Segment mapping not found for user: %s";
    public static final String ERROR_TARGET_USER_NOT_FOUND = "Target user not found in DB2: %s";
    public static final String ERROR_KAFKA_MESSAGE_NOT_FOUND = "No Kafka message found in context";
    public static final String ERROR_DATABASE_CONNECTION_FAILED = "Database connection verification failed";
    public static final String ERROR_KAFKA_CONNECTION_FAILED = "Kafka connection verification failed";
    public static final String ERROR_MESSAGE_VALIDATION_FAILED = "Message validation failed";
    public static final String ERROR_NO_USERS_IN_CONTEXT = "No users found in context";
    public static final String ERROR_NO_KAFKA_MESSAGES_IN_CONTEXT = "No Kafka messages found in context";
}

