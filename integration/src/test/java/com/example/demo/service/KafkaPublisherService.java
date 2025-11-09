package com.example.demo.service;

import com.example.demo.config.IntegrationProperties;
import com.example.demo.kafka.AvroRecordBuilder;
import com.example.demo.kafka.KafkaTestPublisher;
import org.apache.avro.Schema;
import org.apache.avro.generic.GenericRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.Map;

/**
 * Service for publishing messages to Kafka topics.
 * Handles topic initialization and message publishing with proper Avro/JSON handling.
 * This service is completely isolated from the main application.
 */
@Service
public class KafkaPublisherService {

    private static final Logger log = LoggerFactory.getLogger(KafkaPublisherService.class);

    private final KafkaTestPublisher kafkaTestPublisher;
    private final IntegrationProperties integrationProperties;
    private Schema eventSchema;

    @Autowired
    public KafkaPublisherService(
            KafkaTestPublisher kafkaTestPublisher,
            IntegrationProperties integrationProperties) {
        this.kafkaTestPublisher = kafkaTestPublisher;
        this.integrationProperties = integrationProperties;
        loadSchema();
    }

    /**
     * Load Avro schema from resources.
     */
    private void loadSchema() {
        try {
            InputStream schemaStream = getClass().getClassLoader()
                .getResourceAsStream("avro/schema/snapshot-event.avsc");
            if (schemaStream == null) {
                log.warn("Avro schema file not found: avro/schema/snapshot-event.avsc");
                return;
            }
            this.eventSchema = new Schema.Parser().parse(schemaStream);
            schemaStream.close();
            log.info("Loaded Avro schema successfully");
        } catch (Exception e) {
            log.error("Failed to load Avro schema", e);
            throw new RuntimeException("Failed to load Avro schema", e);
        }
    }

    /**
     * Initialize a Kafka topic for publishing messages.
     * Note: Topic initialization is typically handled by Kafka infrastructure.
     * This method can be extended to verify topic existence if needed.
     *
     * @param topicKey The topic key from configuration (e.g., "user-events")
     */
    public void initializeTopic(String topicKey) {
        log.info("Initializing Kafka topic: {}", topicKey);
        // Topic initialization logic can be added here if needed
        // For now, we assume topics are pre-configured or auto-created
    }

    /**
     * Build Avro payload from data map.
     *
     * @param messageData Data map containing message fields
     * @return GenericRecord representing the Avro payload
     * @throws RuntimeException if payload building fails
     */
    public GenericRecord buildAvroPayload(Map<String, Object> messageData) {
        if (eventSchema == null) {
            throw new IllegalStateException("Avro schema not loaded. Cannot build payload.");
        }
        AvroRecordBuilder builder = new AvroRecordBuilder(eventSchema);
        messageData.forEach(builder::set);
        return builder.build();
    }

    /**
     * Publish Avro message to Kafka topic with default headers.
     *
     * @param topicKey Topic key from configuration
     * @param payload Avro GenericRecord payload
     * @throws RuntimeException if publishing fails
     */
    public void publishAvroMessage(String topicKey, GenericRecord payload) {
        publishAvroMessage(topicKey, payload, null);
    }

    /**
     * Publish Avro message to Kafka topic with custom headers.
     * Headers will be merged with default headers from configuration.
     *
     * @param topicKey Topic key from configuration (can be topic name or key)
     * @param payload Avro GenericRecord payload
     * @param additionalHeaders Additional Kafka headers (merged with default headers)
     * @throws RuntimeException if publishing fails
     */
    public void publishAvroMessage(String topicKey, GenericRecord payload, Map<String, String> additionalHeaders) {
        log.info("Publishing Avro message to topic: {}", topicKey);
        // Use topicKey directly as topic name, or map it from configuration if needed
        String topicName = topicKey;
        kafkaTestPublisher.publish(topicName, payload, additionalHeaders);
    }

    /**
     * Build Avro payload from data map and publish to Kafka topic.
     * This is a convenience method that combines build and publish operations.
     *
     * @param topicKey Topic key from configuration
     * @param messageData Data map containing message fields
     * @throws RuntimeException if build or publish fails
     */
    public void buildAndPublishAvroMessage(String topicKey, Map<String, Object> messageData) {
        GenericRecord payload = buildAvroPayload(messageData);
        publishAvroMessage(topicKey, payload);
    }

    /**
     * Build Avro payload from data map and publish to Kafka topic with custom headers.
     * This is a convenience method that combines build and publish operations.
     *
     * @param topicKey Topic key from configuration
     * @param messageData Data map containing message fields
     * @param additionalHeaders Additional Kafka headers (merged with default headers)
     * @throws RuntimeException if build or publish fails
     */
    public void buildAndPublishAvroMessage(String topicKey, Map<String, Object> messageData, Map<String, String> additionalHeaders) {
        GenericRecord payload = buildAvroPayload(messageData);
        publishAvroMessage(topicKey, payload, additionalHeaders);
    }

    /**
     * Get the loaded event schema.
     *
     * @return Avro Schema or null if not loaded
     */
    public Schema getEventSchema() {
        return eventSchema;
    }
}

