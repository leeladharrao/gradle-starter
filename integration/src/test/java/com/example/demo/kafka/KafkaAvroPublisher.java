package com.example.demo.kafka;

import com.example.demo.utils.ConfigReader;
import io.confluent.kafka.serializers.KafkaAvroSerializer;
import org.apache.avro.generic.GenericRecord;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.Header;
import org.apache.kafka.common.header.internals.RecordHeader;

import java.util.*;
import java.util.logging.Logger;

/**
 * Utility class for publishing Avro messages to Kafka topics with headers.
 * This class handles the creation and publishing of Kafka messages using Avro serialization.
 */
public class KafkaAvroPublisher {
    private static final Logger logger = Logger.getLogger(KafkaAvroPublisher.class.getName());
    private Producer<String, GenericRecord> producer;
    private final AvroRecordBuilder avroRecordBuilder;
    
    public KafkaAvroPublisher() {
        this.avroRecordBuilder = new AvroRecordBuilder();
        initializeProducer();
    }
    
    /**
     * Initializes the Kafka producer with Avro serializer configuration
     */
    private void initializeProducer() {
        Properties props = new Properties();
        props.put("bootstrap.servers", ConfigReader.getKafkaBootstrapServers());
        props.put("key.serializer", ConfigReader.getKafkaKeySerializer());
        props.put("value.serializer", KafkaAvroSerializer.class.getName());
        props.put("schema.registry.url", ConfigReader.getKafkaSchemaRegistryUrl());
        props.put("acks", "all");
        props.put("retries", 3);
        props.put("max.in.flight.requests.per.connection", 1);
        
        producer = new KafkaProducer<>(props);
        logger.info("Kafka producer initialized with bootstrap servers: " + ConfigReader.getKafkaBootstrapServers());
    }
    
    /**
     * Publishes an Avro message to a Kafka topic with headers
     * 
     * @param topic the Kafka topic name
     * @param key the message key
     * @param avroRecord the Avro generic record
     * @param headers map of header key-value pairs
     * @return the RecordMetadata future (can be used to wait for completion)
     */
    public void publishMessage(String topic, String key, GenericRecord avroRecord, Map<String, String> headers) {
        try {
            ProducerRecord<String, GenericRecord> record = new ProducerRecord<>(topic, key, avroRecord);
            
            // Add headers if provided
            if (headers != null && !headers.isEmpty()) {
                List<Header> kafkaHeaders = new ArrayList<>();
                for (Map.Entry<String, String> header : headers.entrySet()) {
                    kafkaHeaders.add(new RecordHeader(header.getKey(), header.getValue().getBytes()));
                }
                record.headers().add((Header) kafkaHeaders);
            }
            
            producer.send(record, (metadata, exception) -> {
                if (exception != null) {
                    logger.severe("Error sending message to topic " + topic + ": " + exception.getMessage());
                } else {
                    logger.info("Message sent successfully to topic: " + metadata.topic() + 
                               ", partition: " + metadata.partition() + 
                               ", offset: " + metadata.offset());
                }
            });
            
            // Flush to ensure message is sent immediately
            producer.flush();
            
            logger.info("Published Avro message to topic: " + topic + " with key: " + key);
        } catch (Exception e) {
            logger.severe("Failed to publish message to Kafka: " + e.getMessage());
            throw new RuntimeException("Failed to publish message to Kafka", e);
        }
    }
    
    /**
     * Publishes a message to the user-sync-events topic with account and segment data
     * 
     * @param accountId the account ID
     * @param segmentId the segment ID
     * @param mappingData additional mapping data from PostgreSQL
     */
    public void publishUserSyncEvent(Object accountId, Object segmentId, Map<String, Object> mappingData) {
        String topic = ConfigReader.getKafkaTopicUserSyncEvents();
        String key = accountId != null ? accountId.toString() : UUID.randomUUID().toString();
        
        // Build Avro record with account and segment data
        Map<String, Object> payloadData = new HashMap<>();
        payloadData.put("myid", accountId);
        payloadData.put("myname", "Account_" + accountId);
        
        // Add segment information
        List<Map<String, Object>> segments = new ArrayList<>();
        Map<String, Object> segment = new HashMap<>();
        segment.put("segment", segmentId);
        segment.put("segmentname", "Segment_" + segmentId);
        if (mappingData != null) {
            segment.put("mapid", mappingData.get("map_id"));
            segment.put("mapname", mappingData.get("map_name"));
        }
        segments.add(segment);
        payloadData.put("present", segments);
        
        // Build header
        Map<String, Object> headerData = new HashMap<>();
        headerData.put("eventName", ConfigReader.getKafkaHeaderEventName());
        headerData.put("trigger", Collections.singletonList("user-sync"));
        
        // Create Avro record
        GenericRecord avroRecord = avroRecordBuilder.buildSnapshotEvent(headerData, payloadData);
        
        // Create headers
        Map<String, String> headers = new HashMap<>();
        headers.put("event-name", ConfigReader.getKafkaHeaderEventName());
        headers.put("content-type", ConfigReader.getKafkaHeaderContentType());
        
        // Publish message
        publishMessage(topic, key, avroRecord, headers);
    }
    
    /**
     * Flushes any pending messages and closes the producer
     */
    public void close() {
        if (producer != null) {
            producer.flush();
            producer.close();
            logger.info("Kafka producer closed");
        }
    }
}

