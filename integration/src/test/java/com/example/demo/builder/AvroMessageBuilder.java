package com.example.demo.builder;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.*;

/**
 * Builder for creating Kafka messages in Avro format (as JSON)
 * For integration tests, we work with JSON representation of Avro messages
 */
public class AvroMessageBuilder {
    private static final Logger logger = LoggerFactory.getLogger(AvroMessageBuilder.class);
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    private String userId;
    private String accountId;
    private String segment;
    private String action;
    private long timestamp;
    private Map<String, Object> metadata;

    public AvroMessageBuilder() {
        this.metadata = new HashMap<>();
        this.timestamp = Instant.now().toEpochMilli();
    }

    public AvroMessageBuilder userId(String userId) {
        this.userId = userId;
        return this;
    }

    public AvroMessageBuilder accountId(String accountId) {
        this.accountId = accountId;
        return this;
    }

    public AvroMessageBuilder segment(String segment) {
        this.segment = segment;
        return this;
    }

    public AvroMessageBuilder action(String action) {
        this.action = action;
        return this;
    }

    public AvroMessageBuilder timestamp(long timestamp) {
        this.timestamp = timestamp;
        return this;
    }

    public AvroMessageBuilder addMetadata(String key, Object value) {
        this.metadata.put(key, value);
        return this;
    }

    /**
     * Build the message as a JSON string
     */
    public String buildJson() {
        Map<String, Object> message = new LinkedHashMap<>();
        message.put("userId", userId);
        message.put("accountId", accountId);
        message.put("segment", segment);
        message.put("action", action != null ? action : "SYNC");
        message.put("timestamp", timestamp);
        message.put("metadata", metadata);

        String json = gson.toJson(message);
        logger.debug("Avro message built: {}", json);
        return json;
    }

    /**
     * Get headers for the Kafka message
     */
    public Map<String, String> buildHeaders() {
        Map<String, String> headers = new HashMap<>();
        headers.put("content-type", "application/json");
        headers.put("schema-version", "1.0");
        headers.put("timestamp", String.valueOf(timestamp));
        headers.put("userId", userId);
        return headers;
    }

    /**
     * Build complete message object for Kafka producer
     */
    public Map<String, Object> buildComplete() {
        Map<String, Object> message = new HashMap<>();
        message.put("key", userId); // Key for partitioning
        message.put("value", buildJson());
        message.put("headers", buildHeaders());
        return message;
    }

    /**
     * Parse a JSON message back to a map
     */
    public static Map<String, Object> parseJson(String jsonString) {
        @SuppressWarnings("unchecked")
        Map<String, Object> map = gson.fromJson(jsonString, Map.class);
        return map;
    }

    /**
     * Validate message structure
     */
    public boolean validate() {
        if (userId == null || userId.isEmpty()) {
            logger.error("userId is required");
            return false;
        }
        if (accountId == null || accountId.isEmpty()) {
            logger.error("accountId is required");
            return false;
        }
        if (segment == null || segment.isEmpty()) {
            logger.error("segment is required");
            return false;
        }
        return true;
    }
}