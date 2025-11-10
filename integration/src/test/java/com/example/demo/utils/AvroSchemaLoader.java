package com.example.demo.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.avro.Schema;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for loading and caching Avro schemas
 * Loads schema files from resources and caches them for reuse
 */
@Component
@Slf4j
public class AvroSchemaLoader {

    private static final String SCHEMAS_PATH = "schemas/";
    private static final String SCHEMA_EXTENSION = ".avsc";
    private final Map<String, Schema> schemaCache = new HashMap<>();

    /**
     * Load Avro schema by name
     * Schemas should be located in resources/schemas/ directory
     * Example: loadSchema("AccountEvent") loads schemas/AccountEvent.avsc
     */
    public Schema loadSchema(String schemaName) {
        log.debug("Loading Avro schema: {}", schemaName);

        // Check cache first
        if (schemaCache.containsKey(schemaName)) {
            log.debug("Schema {} found in cache", schemaName);
            return schemaCache.get(schemaName);
        }

        try {
            String schemaPath = SCHEMAS_PATH + schemaName + SCHEMA_EXTENSION;
            ClassPathResource resource = new ClassPathResource(schemaPath);

            if (!resource.exists()) {
                throw new IOException("Schema file not found: " + schemaPath);
            }

            String schemaJson = new String(resource.getInputStream().readAllBytes());
            Schema schema = new Schema.Parser().parse(schemaJson);

            // Cache the schema
            schemaCache.put(schemaName, schema);
            log.info("Schema {} loaded and cached successfully", schemaName);

            return schema;
        } catch (IOException e) {
            log.error("Failed to load schema: {}", schemaName, e);
            throw new RuntimeException("Failed to load Avro schema: " + schemaName, e);
        }
    }

    /**
     * Load schema from file path
     */
    public Schema loadSchemaFromPath(String filePath) {
        log.debug("Loading Avro schema from path: {}", filePath);

        try {
            String schemaJson = new String(Files.readAllBytes(Paths.get(filePath)));
            Schema schema = new Schema.Parser().parse(schemaJson);
            log.info("Schema loaded from path: {}", filePath);
            return schema;
        } catch (IOException e) {
            log.error("Failed to load schema from path: {}", filePath, e);
            throw new RuntimeException("Failed to load Avro schema from path: " + filePath, e);
        }
    }

    /**
     * Load schema from raw JSON string
     */
    public Schema loadSchemaFromJson(String schemaJson) {
        log.debug("Loading Avro schema from JSON string");

        try {
            Schema schema = new Schema.Parser().parse(schemaJson);
            log.info("Schema loaded from JSON string");
            return schema;
        } catch (Exception e) {
            log.error("Failed to parse schema JSON", e);
            throw new RuntimeException("Failed to parse Avro schema JSON", e);
        }
    }

    /**
     * Get schema by name with caching
     */
    public Schema getSchema(String schemaName) {
        return loadSchema(schemaName);
    }

    /**
     * Clear schema cache (useful for testing)
     */
    public void clearCache() {
        log.info("Clearing schema cache");
        schemaCache.clear();
    }

    /**
     * Get all cached schemas
     */
    public Map<String, Schema> getCachedSchemas() {
        return new HashMap<>(schemaCache);
    }

    /**
     * Check if schema is cached
     */
    public boolean isSchemaCached(String schemaName) {
        return schemaCache.containsKey(schemaName);
    }

    /**
     * Get cache size
     */
    public int getCacheSize() {
        return schemaCache.size();
    }

    /**
     * Load AccountEvent schema (commonly used)
     */
    public Schema loadAccountEventSchema() {
        return loadSchema("AccountEvent");
    }

    /**
     * Validate schema has required field
     */
    public boolean hasField(Schema schema, String fieldName) {
        return schema.getField(fieldName) != null;
    }

    /**
     * Get schema field type
     */
    public Schema.Type getFieldType(Schema schema, String fieldName) {
        Schema.Field field = schema.getField(fieldName);
        if (field == null) {
            throw new IllegalArgumentException("Field not found: " + fieldName);
        }
        return field.schema().getType();
    }

    /**
     * Log schema details (useful for debugging)
     */
    public void logSchemaDetails(String schemaName) {
        try {
            Schema schema = loadSchema(schemaName);
            log.info("Schema: {} - {}", schemaName, schema.getName());
            log.info("Namespace: {}", schema.getNamespace());
            log.info("Fields:");
            schema.getFields().forEach(field ->
                    log.info("  - {}: {}", field.name(), field.schema().getType())
            );
        } catch (Exception e) {
            log.error("Failed to log schema details", e);
        }
    }
}