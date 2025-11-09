package com.example.demo.service;

import org.apache.avro.generic.GenericRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.Header;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.util.concurrent.ListenableFuture;
import org.springframework.util.concurrent.ListenableFutureCallback;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Kafka Producer Service
 * Service layer for Kafka message production operations
 * Follows Spring Boot service pattern with proper logging and error handling
 */
@Service
public class KafkaProducerService {

    private static final Logger log = LoggerFactory.getLogger(KafkaProducerService.class);
    private final KafkaTemplate<String, GenericRecord> kafkaAvroTemplate;

    @Value("${spring.kafka.topics.user-sync-events.name:user-sync-events}")
    private String userSyncEventsTopic;

    public KafkaProducerService(KafkaTemplate<String, GenericRecord> kafkaAvroTemplate) {
        this.kafkaAvroTemplate = kafkaAvroTemplate;
    }

    /**
     * Send Avro GenericRecord message to Kafka topic with headers
     * @param topic the Kafka topic name
     * @param key the message key
     * @param record the Avro GenericRecord
     * @param headers optional message headers
     */
    public void sendAvroMessage(String topic, String key, GenericRecord record, Map<String, String> headers) {
        List<Header> kafkaHeaders = buildKafkaHeaders(headers);
        
        ProducerRecord<String, GenericRecord> producerRecord = new ProducerRecord<>(
                topic, null, key, record, kafkaHeaders
        );
        
        try {
            kafkaAvroTemplate.send(producerRecord);
            kafkaAvroTemplate.flush();
            log.info("Successfully sent Avro message to topic: {} with key: {}", topic, key);
        } catch (Exception ex) {
            log.error("Failed to send Avro message to topic: {} with key: {}", topic, key, ex);
            throw new RuntimeException("Failed to send Kafka message", ex);
        }
    }

    /**
     * Send Avro message to user-sync-events topic with batch ID
     */
    public void sendUserSyncEvent(GenericRecord record, String accountId, String batchId) {
        Map<String, String> headers = Map.of(
                "batch_id", batchId,
                "correlation_id", UUID.randomUUID().toString(),
                "timestamp", String.valueOf(System.currentTimeMillis()),
                "message-type", "user-sync-event"
        );
        sendAvroMessage(userSyncEventsTopic, accountId, record, headers);
    }

    /**
     * Send Avro message to user-sync-events topic
     */
    public void sendUserSyncEvent(GenericRecord record, String accountId) {
        sendAvroMessage(userSyncEventsTopic, accountId, record, null);
    }

    /**
     * Build Kafka headers from Map
     */
    private List<Header> buildKafkaHeaders(Map<String, String> headers) {
        List<Header> kafkaHeaders = new ArrayList<>();
        if (headers != null) {
            headers.forEach((key, value) -> 
                    kafkaHeaders.add(new RecordHeader(key, value.getBytes(StandardCharsets.UTF_8)))
            );
        }
        return kafkaHeaders;
    }
}
