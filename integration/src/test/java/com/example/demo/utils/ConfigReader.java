package com.example.demo.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Logger;

/**
 * Utility class for reading configuration values from config.properties file.
 * This class provides methods to retrieve configuration values with optional defaults.
 */
public class ConfigReader {
    private static final Logger logger = Logger.getLogger(ConfigReader.class.getName());
    private static final String CONFIG_FILE = "config.properties";
    private static Properties properties;
    
    static {
        loadProperties();
    }
    
    /**
     * Loads properties from config.properties file
     */
    private static void loadProperties() {
        properties = new Properties();
        try (InputStream inputStream = ConfigReader.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (inputStream == null) {
                logger.severe("Configuration file " + CONFIG_FILE + " not found in classpath");
                throw new RuntimeException("Configuration file " + CONFIG_FILE + " not found");
            }
            properties.load(inputStream);
            logger.info("Configuration file loaded successfully");
        } catch (IOException e) {
            logger.severe("Error loading configuration file: " + e.getMessage());
            throw new RuntimeException("Failed to load configuration file", e);
        }
    }
    
    /**
     * Gets a property value by key
     * 
     * @param key the property key
     * @return the property value, or null if not found
     */
    public static String getProperty(String key) {
        // First check system properties (for environment variables)
        String value = System.getProperty(key);
        if (value != null && !value.isEmpty()) {
            return value;
        }
        // Then check environment variables (converted to property key format)
        String envKey = key.toUpperCase().replace(".", "_");
        value = System.getenv(envKey);
        if (value != null && !value.isEmpty()) {
            return value;
        }
        // Finally check properties file
        return properties.getProperty(key);
    }
    
    /**
     * Gets a property value by key with a default value
     * 
     * @param key the property key
     * @param defaultValue the default value to return if key is not found
     * @return the property value or defaultValue if not found
     */
    public static String getProperty(String key, String defaultValue) {
        String value = getProperty(key);
        return value != null ? value : defaultValue;
    }
    
    /**
     * Gets an integer property value
     * 
     * @param key the property key
     * @param defaultValue the default value to return if key is not found or invalid
     * @return the integer value or defaultValue
     */
    public static int getIntProperty(String key, int defaultValue) {
        String value = getProperty(key);
        if (value == null || value.isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            logger.warning("Invalid integer value for key " + key + ": " + value + ". Using default: " + defaultValue);
            return defaultValue;
        }
    }
    
    /**
     * Gets a boolean property value
     * 
     * @param key the property key
     * @param defaultValue the default value to return if key is not found
     * @return the boolean value or defaultValue
     */
    public static boolean getBooleanProperty(String key, boolean defaultValue) {
        String value = getProperty(key);
        if (value == null || value.isEmpty()) {
            return defaultValue;
        }
        return Boolean.parseBoolean(value);
    }
    
    // PostgreSQL configuration getters
    public static String getPostgresUrl() {
        return getProperty("postgres.url");
    }
    
    public static String getPostgresUsername() {
        return getProperty("postgres.username");
    }
    
    public static String getPostgresPassword() {
        return getProperty("postgres.password");
    }
    
    public static String getPostgresDriver() {
        return getProperty("postgres.driver");
    }
    
    // DB2 configuration getters
    public static String getDb2Url() {
        return getProperty("db2.url");
    }
    
    public static String getDb2Username() {
        return getProperty("db2.username");
    }
    
    public static String getDb2Password() {
        return getProperty("db2.password");
    }
    
    public static String getDb2Driver() {
        return getProperty("db2.driver");
    }
    
    // Kafka configuration getters
    public static String getKafkaBootstrapServers() {
        return getProperty("kafka.bootstrap.servers");
    }
    
    public static String getKafkaTopicUserSyncEvents() {
        return getProperty("kafka.topic.user.sync.events");
    }
    
    public static String getKafkaSchemaRegistryUrl() {
        return getProperty("kafka.schema.registry.url");
    }
    
    public static String getKafkaKeySerializer() {
        return getProperty("kafka.key.serializer");
    }
    
    public static String getKafkaValueSerializer() {
        return getProperty("kafka.value.serializer");
    }
    
    // Test configuration getters
    public static int getTestTimeoutSeconds() {
        return getIntProperty("test.timeout.seconds", 180);
    }
    
    public static int getTestPollIntervalMillis() {
        return getIntProperty("test.poll.interval.millis", 5000);
    }
    
    public static int getTestMaxRetries() {
        return getIntProperty("test.max.retries", 10);
    }
    
    // Query configuration getters
    public static String getPostgresQueryAccountSegment() {
        return getProperty("postgres.query.account.segment");
    }
    
    public static String getPostgresQueryMappingData() {
        return getProperty("postgres.query.mapping.data");
    }
    
    public static String getDb2QueryTargetUsers() {
        return getProperty("db2.query.target.users");
    }
    
    // Kafka message configuration getters
    public static String getKafkaHeaderEventName() {
        return getProperty("kafka.header.event.name");
    }
    
    public static String getKafkaHeaderContentType() {
        return getProperty("kafka.header.content.type");
    }
}

