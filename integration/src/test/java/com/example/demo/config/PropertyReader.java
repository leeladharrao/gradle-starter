package com.example.demo.config;

import com.example.demo.constants.ApplicationConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Property reader for loading configuration from config.properties file
 */
public class PropertyReader {
    private static final Logger logger = LoggerFactory.getLogger(PropertyReader.class);
    private static final String PROPERTIES_FILE = "/config.properties";
    private static Properties properties;

    static {
        properties = new Properties();
        loadProperties();
    }

    private static void loadProperties() {
        try (InputStream inputStream = PropertyReader.class.getResourceAsStream(PROPERTIES_FILE)) {
            if (inputStream == null) {
                throw new RuntimeException("Configuration file not found: " + PROPERTIES_FILE);
            }
            properties.load(inputStream);
            logger.info("Configuration file loaded successfully: {}", PROPERTIES_FILE);
        } catch (IOException e) {
            logger.error("Failed to load properties file: {}", PROPERTIES_FILE, e);
            throw new RuntimeException("Failed to load properties file: " + PROPERTIES_FILE, e);
        }
    }

    /**
     * Get property value by key
     * First checks system properties, then environment variables, then properties file
     */
    public static String get(String key) {
        // Check system properties first
        String value = System.getProperty(key);
        if (value != null && !value.isEmpty()) {
            return value;
        }

        // Check environment variables (convert key to ENV format: postgres.host -> POSTGRES_HOST)
        String envKey = key.toUpperCase().replace(".", "_").replace("-", "_");
        value = System.getenv(envKey);
        if (value != null && !value.isEmpty()) {
            return value;
        }

        // Check properties file
        value = properties.getProperty(key);
        if (value == null) {
            logger.warn("Property not found: {}", key);
            throw new IllegalArgumentException("Property not found: " + key);
        }
        return value;
    }

    /**
     * Get property value with default
     */
    public static String get(String key, String defaultValue) {
        try {
            return get(key);
        } catch (IllegalArgumentException e) {
            return defaultValue;
        }
    }

    /**
     * Get integer property
     */
    public static int getInt(String key) {
        String value = get(key);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            logger.error("Invalid integer value for key {}: {}", key, value);
            throw new IllegalArgumentException("Invalid integer value for key: " + key, e);
        }
    }

    /**
     * Get integer property with default
     */
    public static int getInt(String key, int defaultValue) {
        try {
            return getInt(key);
        } catch (IllegalArgumentException e) {
            return defaultValue;
        }
    }

    /**
     * Get boolean property
     */
    public static boolean getBoolean(String key, boolean defaultValue) {
        String value = get(key, String.valueOf(defaultValue));
        return Boolean.parseBoolean(value);
    }

    /**
     * Get long property
     */
    public static long getLong(String key) {
        String value = get(key);
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            logger.error("Invalid long value for key {}: {}", key, value);
            throw new IllegalArgumentException("Invalid long value for key: " + key, e);
        }
    }

    /**
     * Get long property with default
     */
    public static long getLong(String key, long defaultValue) {
        try {
            return getLong(key);
        } catch (IllegalArgumentException e) {
            return defaultValue;
        }
    }

    /**
     * Reload properties from file
     */
    public static void reload() {
        properties.clear();
        loadProperties();
        logger.info("Properties reloaded");
    }
}