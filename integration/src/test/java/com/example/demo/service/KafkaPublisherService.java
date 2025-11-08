package com.example.demo.service;

import com.example.demo.config.KafkaTopicConfig;
import com.example.demo.util.AvroRecordBuilder;
import com.example.demo.util.KafkaProducerUtil;
import org.apache.avro.generic.GenericRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Service for publishing messages to Kafka topics.
 * Handles topic initialization and message publishing with proper Avro/JSON handling.
 */
@Service
public class KafkaPublisherService {

    private final KafkaProducerUtil kafkaProducerUtil;
    private final AvroRecordBuilder avroRecordBuilder;
    private final KafkaTopicConfig topicConfig;

    @Autowired
    public KafkaPublisherService(
            KafkaProducerUtil kafkaProducerUtil,
            AvroRecordBuilder avroRecordBuilder,
            KafkaTopicConfig topicConfig) {
        this.kafkaProducerUtil = kafkaProducerUtil;
        this.avroRecordBuilder = avroRecordBuilder;
        this.topicConfig = topicConfig;
    }

    /**
     * Initialize a Kafka topic for publishing messages.
     * This method should be called before publishing messages to ensure the topic is ready.
     *
     * @param topicKey The topic key from configuration (e.g., "user-events")
     * @throws RuntimeException if topic initialization fails
     */
    public void initializeTopic(String topicKey) {
        kafkaProducerUtil.initTopic(topicKey);
    }

    /**
     * Build Avro payload from JSON string.
     *
     * @param jsonString JSON string to convert to Avro
     * @return GenericRecord representing the Avro payload
     * @throws RuntimeException if payload building fails
     */
    public GenericRecord buildAvroPayload(String jsonString) {
        return kafkaProducerUtil.buildPayload(jsonString);
    }

    /**
     * Build Avro payload from data map.
     *
     * @param messageData Data map containing message fields
     * @return GenericRecord representing the Avro payload
     * @throws RuntimeException if payload building fails
     */
    public GenericRecord buildAvroPayload(Map<String, String> messageData) {
        return kafkaProducerUtil.buildPayload(messageData);
    }

    /**
     * Publish Avro message to Kafka topic with default headers.
     *
     * @param topicKey Topic key from configuration
     * @param payload Avro GenericRecord payload
     * @throws RuntimeException if publishing fails
     */
    public void publishAvroMessage(String topicKey, GenericRecord payload) {
        kafkaProducerUtil.publish(topicKey, payload);
    }

    /**
     * Publish Avro message to Kafka topic with custom headers.
     * Headers will be merged with default headers from configuration.
     *
     * @param topicKey Topic key from configuration
     * @param payload Avro GenericRecord payload
     * @param additionalHeaders Additional Kafka headers (merged with default headers)
     * @throws RuntimeException if publishing fails
     */
    public void publishAvroMessage(String topicKey, GenericRecord payload, Map<String, String> additionalHeaders) {
        kafkaProducerUtil.publish(topicKey, payload, additionalHeaders);
    }

    /**
     * Publish raw JSON message to Kafka topic (no Avro conversion).
     * Uses default headers from configuration.
     *
     * @param topicKey Topic key from configuration
     * @param jsonString Raw JSON string
     * @throws RuntimeException if publishing fails
     */
    public void publishJsonMessage(String topicKey, String jsonString) {
        kafkaProducerUtil.sendJsonMessage(topicKey, jsonString);
    }

    /**
     * Publish raw JSON message to Kafka topic with custom headers (no Avro conversion).
     * Headers will be merged with default headers from configuration.
     *
     * @param topicKey Topic key from configuration
     * @param jsonString Raw JSON string
     * @param additionalHeaders Additional Kafka headers (merged with default headers)
     * @throws RuntimeException if publishing fails
     */
    public void publishJsonMessage(String topicKey, String jsonString, Map<String, String> additionalHeaders) {
        kafkaProducerUtil.sendJsonMessage(topicKey, jsonString, additionalHeaders);
    }

    /**
     * Build Avro payload from JSON and publish to Kafka topic.
     * This is a convenience method that combines build and publish operations.
     *
     * @param topicKey Topic key from configuration
     * @param jsonString JSON string to convert to Avro and publish
     * @throws RuntimeException if build or publish fails
     */
    public void buildAndPublishAvroMessage(String topicKey, String jsonString) {
        GenericRecord payload = buildAvroPayload(jsonString);
        publishAvroMessage(topicKey, payload);
    }

    /**
     * Build Avro payload from JSON and publish to Kafka topic with custom headers.
     * This is a convenience method that combines build and publish operations.
     *
     * @param topicKey Topic key from configuration
     * @param jsonString JSON string to convert to Avro and publish
     * @param additionalHeaders Additional Kafka headers (merged with default headers)
     * @throws RuntimeException if build or publish fails
     */
    public void buildAndPublishAvroMessage(String topicKey, String jsonString, Map<String, String> additionalHeaders) {
        GenericRecord payload = buildAvroPayload(jsonString);
        publishAvroMessage(topicKey, payload, additionalHeaders);
    }

    /**
     * Build Avro payload from data map and publish to Kafka topic.
     * This is a convenience method that combines build and publish operations.
     *
     * @param topicKey Topic key from configuration
     * @param messageData Data map containing message fields
     * @throws RuntimeException if build or publish fails
     */
    public void buildAndPublishAvroMessage(String topicKey, Map<String, String> messageData) {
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
    public void buildAndPublishAvroMessage(String topicKey, Map<String, String> messageData, Map<String, String> additionalHeaders) {
        GenericRecord payload = buildAvroPayload(messageData);
        publishAvroMessage(topicKey, payload, additionalHeaders);
    }

    /**
     * Check if a topic is configured.
     *
     * @param topicKey Topic key to check
     * @return true if topic is configured, false otherwise
     */
    public boolean isTopicConfigured(String topicKey) {
        return topicConfig.getTopicConfig(topicKey) != null;
    }

    /**
     * Get topic configuration.
     *
     * @param topicKey Topic key
     * @return Topic configuration or null if not found
     */
    public KafkaTopicConfig.TopicConfig getTopicConfig(String topicKey) {
        return topicConfig.getTopicConfig(topicKey);
    }

    /**
     * Cleanup resources (closes producers and admin clients).
     * Should be called when done with the service.
     */
    public void cleanup() {
        kafkaProducerUtil.cleanup();
    }
}

