package com.example.demo.service;

import com.example.demo.dto.UserSyncEventDto;
import org.apache.avro.Schema;
import org.apache.avro.generic.GenericData;
import org.apache.avro.generic.GenericRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
 * Follows Spring Boot service pattern with proper logging and error handling
 */
@Service
public class AvroMessageService {

    private static final Logger log = LoggerFactory.getLogger(AvroMessageService.class);
    private final ResourceLoader resourceLoader;
    private volatile Schema userSyncEventSchema;

    @Value("${spring.kafka.topics.user-sync-events.name:user-sync-events}")
    private String topicName;

    public AvroMessageService(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    /**
     * Create Avro GenericRecord from account data
     * @param accountData account data map
     * @param headers optional headers map
     * @return Avro GenericRecord
     * @throws IOException if schema cannot be loaded
     */
    public GenericRecord createUserSyncEvent(Map<String, Object> accountData, Map<String, String> headers) 
            throws IOException {
        Schema schema = loadSchema();
        UserSyncEventDto dto = UserSyncEventDto.fromMap(accountData, headers);
        return dto.toGenericRecord(schema);
    }

    /**
     * Create Avro GenericRecord with default schema (fallback if schema file not available)
     * @param accountData account data map
     * @param headers optional headers map
     * @return Avro GenericRecord
     */
    public GenericRecord createUserSyncEventWithDefaultSchema(Map<String, Object> accountData, 
                                                               Map<String, String> headers) {
        log.warn("Using default Avro schema - schema file not found");
        
        Schema schema = getDefaultSchema();
        UserSyncEventDto dto = UserSyncEventDto.fromMap(accountData, headers);
        return dto.toGenericRecord(schema);
    }

    /**
     * Load Avro schema from resources (thread-safe lazy initialization)
     */
    private Schema loadSchema() throws IOException {
        if (userSyncEventSchema == null) {
            synchronized (this) {
                if (userSyncEventSchema == null) {
                    Resource resource = resourceLoader.getResource("classpath:avro/schema/user-sync-event.avsc");
                    if (!resource.exists()) {
                        throw new IOException("Schema file not found: avro/schema/user-sync-event.avsc");
                    }
                    
                    try (InputStream inputStream = resource.getInputStream()) {
                        Schema.Parser parser = new Schema.Parser();
                        userSyncEventSchema = parser.parse(inputStream);
                        log.info("Loaded Avro schema from resource: {}", resource.getURI());
                    }
                }
            }
        }
        return userSyncEventSchema;
    }

    /**
     * Get default schema (inline definition)
     */
    private Schema getDefaultSchema() {
        String schemaString = """
                {
                  "type": "record",
                  "name": "UserSyncEvent",
                  "namespace": "com.example.demo.avro",
                  "fields": [
                    {"name": "accountId", "type": "string"},
                    {"name": "name", "type": "string"},
                    {"name": "email", "type": "string"},
                    {"name": "segmentId", "type": ["null", "string"], "default": null},
                    {"name": "segmentName", "type": ["null", "string"], "default": null},
                    {"name": "segmentCode", "type": ["null", "string"], "default": null},
                    {"name": "batchId", "type": ["null", "string"], "default": null},
                    {"name": "correlationId", "type": ["null", "string"], "default": null}
                  ]
                }
            """;

        try {
            Schema.Parser parser = new Schema.Parser();
            return parser.parse(schemaString);
        } catch (Exception e) {
            log.error("Failed to parse default schema", e);
            throw new RuntimeException("Failed to create default Avro schema", e);
        }
    }
}
