package com.example.demo.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * Utility class for JSON operations
 */
public class JsonUtils {
    private static final Logger logger = LoggerFactory.getLogger(JsonUtils.class);
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    /**
     * Convert object to JSON string
     */
    public static String toJson(Object obj) {
        return gson.toJson(obj);
    }

    /**
     * Convert object to pretty JSON string
     */
    public static String toPrettyJson(Object obj) {
        return gson.toJson(obj);
    }

    /**
     * Parse JSON string to map
     */
    public static Map<String, Object> parseJson(String jsonString) {
        @SuppressWarnings("unchecked")
        Map<String, Object> map = gson.fromJson(jsonString, Map.class);
        return map;
    }

    /**
     * Parse JSON string to specific class
     */
    public static <T> T parseJson(String jsonString, Class<T> classOfT) {
        return gson.fromJson(jsonString, classOfT);
    }

    /**
     * Check if JSON is valid
     */
    public static boolean isValidJson(String jsonString) {
        try {
            JsonParser.parseString(jsonString);
            return true;
        } catch (Exception e) {
            logger.error("Invalid JSON: {}", jsonString, e);
            return false;
        }
    }

    /**
     * Get value from JSON by path (dot notation)
     * Example: "user.profile.name"
     */
    public static Object getValueByPath(Map<String, Object> json, String path) {
        String[] keys = path.split("\\.");
        Object value = json;

        for (String key : keys) {
            if (value instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> map = (Map<String, Object>) value;
                value = map.get(key);
            } else {
                return null;
            }
        }

        return value;
    }

    /**
     * Compare two JSON objects for equality (ignoring order)
     */
    public static boolean jsonEquals(String json1, String json2) {
        try {
            JsonElement element1 = JsonParser.parseString(json1);
            JsonElement element2 = JsonParser.parseString(json2);
            return element1.equals(element2);
        } catch (Exception e) {
            logger.error("Error comparing JSON objects", e);
            return false;
        }
    }

    /**
     * Pretty print JSON
     */
    public static void printJson(Object obj) {
        logger.info("\n{}", toPrettyJson(obj));
    }

    /**
     * Pretty print JSON string
     */
    public static void printJsonString(String jsonString) {
        if (isValidJson(jsonString)) {
            JsonElement element = JsonParser.parseString(jsonString);
            logger.info("\n{}", gson.toJson(element));
        }
    }
}