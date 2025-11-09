package com.example.demo.service;

import org.apache.avro.generic.GenericRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.Header;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Kafka Producer Service
 * Service layer for Kafka message production operations
 * Follows Spring Boot service pattern
 */
@Service
public class KafkaProducerService {

    private final KafkaTemplate<String, GenericRecord> kafkaAvroTemplate;

    @Value("${spring.kafka.topics.user-sync-events.name:user-sync-events}")
    private String userSyncEventsTopic;

    public KafkaProducerService(KafkaTemplate<String, GenericRecord> kafkaAvroTemplate) {
        this.kafkaAvroTemplate = kafkaAvroTemplate;
    }

    /**
     * Send Avro GenericRecord message to Kafka topic with headers
     */
    public void sendAvroMessage(String topic, String key, GenericRecord record, Map<String, String> headers) {
        List<Header> kafkaHeaders = new ArrayList<>();
        if (headers != null) {
            headers.forEach((headerKey, headerValue) -> 
                kafkaHeaders.add(new RecordHeader(headerKey, headerValue.getBytes(StandardCharsets.UTF_8)))
            );
        }
        
        ProducerRecord<String, GenericRecord> producerRecord = new ProducerRecord<>(topic, null, key, record, kafkaHeaders);
        kafkaAvroTemplate.send(producerRecord);
        kafkaAvroTemplate.flush();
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
}

