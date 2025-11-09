package com.example.demo.service;

import org.apache.avro.Schema;
import org.apache.avro.generic.GenericData;
import org.apache.avro.generic.GenericRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

/**
 * Avro Message Service
 * Service layer for building Avro messages
 * Follows Spring Boot service pattern
 */
@Service
public class AvroMessageService {

    private final ResourceLoader resourceLoader;
    private Schema userSyncEventSchema;

    @Value("${spring.kafka.topics.user-sync-events.name:user-sync-events}")
    private String topicName;

    public AvroMessageService(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    /**
     * Load Avro schema from resources
     */
    private Schema loadSchema() throws IOException {
        if (userSyncEventSchema == null) {
            Resource resource = resourceLoader.getResource("classpath:avro/schema/user-sync-event.avsc");
            try (InputStream inputStream = resource.getInputStream()) {
                Schema.Parser parser = new Schema.Parser();
                userSyncEventSchema = parser.parse(inputStream);
            }
        }
        return userSyncEventSchema;
    }

    /**
     * Create Avro GenericRecord from account data
     */
    public GenericRecord createUserSyncEvent(Map<String, Object> accountData, Map<String, String> headers) 
            throws IOException {
        Schema schema = loadSchema();
        GenericRecord record = new GenericData.Record(schema);

        // Map account data to Avro record fields
        // Adjust field names based on your actual Avro schema
        if (accountData.containsKey("account_id")) {
            record.put("accountId", accountData.get("account_id").toString());
        }
        if (accountData.containsKey("account_name")) {
            record.put("name", accountData.get("account_name").toString());
        }
        if (accountData.containsKey("email")) {
            record.put("email", accountData.get("email").toString());
        }
        if (accountData.containsKey("segment_id")) {
            record.put("segmentId", accountData.get("segment_id").toString());
        }
        if (accountData.containsKey("segment_name")) {
            record.put("segmentName", accountData.get("segment_name"));
        }
        if (accountData.containsKey("segment_code")) {
            record.put("segmentCode", accountData.get("segment_code"));
        }

        // Add headers as metadata
        if (headers != null) {
            if (headers.containsKey("batch_id")) {
                record.put("batchId", headers.get("batch_id"));
            }
            if (headers.containsKey("correlation_id")) {
                record.put("correlationId", headers.get("correlation_id"));
            }
        }

        return record;
    }

    /**
     * Create Avro GenericRecord with default schema (if schema file not available)
     */
    public GenericRecord createUserSyncEventWithDefaultSchema(Map<String, Object> accountData, 
                                                               Map<String, String> headers) {
        // Define schema inline if schema file is not available
        String schemaString = "{\n" +
                "  \"type\": \"record\",\n" +
                "  \"name\": \"UserSyncEvent\",\n" +
                "  \"namespace\": \"com.example.demo.avro\",\n" +
                "  \"fields\": [\n" +
                "    {\"name\": \"accountId\", \"type\": \"string\"},\n" +
                "    {\"name\": \"name\", \"type\": \"string\"},\n" +
                "    {\"name\": \"email\", \"type\": \"string\"},\n" +
                "    {\"name\": \"segmentId\", \"type\": [\"null\", \"string\"], \"default\": null},\n" +
                "    {\"name\": \"segmentName\", \"type\": [\"null\", \"string\"], \"default\": null},\n" +
                "    {\"name\": \"segmentCode\", \"type\": [\"null\", \"string\"], \"default\": null},\n" +
                "    {\"name\": \"batchId\", \"type\": [\"null\", \"string\"], \"default\": null},\n" +
                "    {\"name\": \"correlationId\", \"type\": [\"null\", \"string\"], \"default\": null}\n" +
                "  ]\n" +
                "}";

        try {
            Schema.Parser parser = new Schema.Parser();
            Schema schema = parser.parse(schemaString);
            GenericRecord record = new GenericData.Record(schema);

            record.put("accountId", accountData.getOrDefault("account_id", "").toString());
            record.put("name", accountData.getOrDefault("account_name", "").toString());
            record.put("email", accountData.getOrDefault("email", "").toString());
            record.put("segmentId", accountData.getOrDefault("segment_id", null));
            record.put("segmentName", accountData.getOrDefault("segment_name", null));
            record.put("segmentCode", accountData.getOrDefault("segment_code", null));

            if (headers != null) {
                record.put("batchId", headers.getOrDefault("batch_id", null));
                record.put("correlationId", headers.getOrDefault("correlation_id", null));
            }

            return record;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create Avro record", e);
        }
    }
}

