package com.example.demo.utils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.avro.generic.GenericRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.Header;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import org.apache.avro.io.BinaryEncoder;
import org.apache.avro.io.EncoderFactory;
import org.apache.avro.specific.SpecificDatumWriter;

/**
 * Utility class for producing Kafka messages
 * Handles Avro serialization and message publishing
 */
@Component
@Slf4j
public class KafkaProducerUtil {

    private final KafkaTemplate<String, byte[]> kafkaTemplate;

    public KafkaProducerUtil(KafkaTemplate<String, byte[]> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Serialize Avro GenericRecord to bytes
     */
    public byte[] serializeAvroRecord(GenericRecord record) {
        log.debug("Serializing Avro record");

        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            BinaryEncoder encoder = EncoderFactory.get().binaryEncoder(outputStream, null);

            SpecificDatumWriter<GenericRecord> writer = new SpecificDatumWriter<>(record.getSchema());
            writer.write(record, encoder);
            encoder.flush();

            byte[] serialized = outputStream.toByteArray();
            log.debug("Avro record serialized to {} bytes", serialized.length);
            return serialized;
        } catch (Exception e) {
            log.error("Failed to serialize Avro record", e);
            throw new RuntimeException("Failed to serialize Avro record", e);
        }
    }

    /**
     * Produce message with Avro record and headers
     * Returns CompletableFuture for async operations
     */
    public CompletableFuture<SendResult<String, byte[]>> produceMessage(
            String topic,
            String messageKey,
            GenericRecord avroRecord,
            Map<String, String> headers) {

        log.info("Producing Kafka message to topic: {}", topic);

        try {
            // Serialize Avro record
            byte[] serializedValue = serializeAvroRecord(avroRecord);

            // Create producer record
            ProducerRecord<String, byte[]> producerRecord = new ProducerRecord<>(
                    topic, messageKey, serializedValue
            );

            // Add headers
            if (headers != null && !headers.isEmpty()) {
                List<Header> headerList = new ArrayList<>();
                headers.forEach((key, value) -> {
                    headerList.add(new RecordHeader(key, value.getBytes(StandardCharsets.UTF_8)));
                    log.debug("Added header: {} = {}", key, value);
                });

                for (Header header : headerList) {
                    producerRecord.headers().add(header);
                }
            }

            log.info("Sending message to topic: {} with key: {}", topic, messageKey);

            // Send message using KafkaTemplate
            return kafkaTemplate.send(producerRecord)
                    .thenApply(result -> {
                        log.info("Message sent successfully. Partition: {}, Offset: {}",
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                        return result;
                    })
                    .exceptionally(ex -> {
                        log.error("Failed to send message", ex);
                        throw new RuntimeException("Failed to send Kafka message", ex);
                    });
        } catch (Exception e) {
            log.error("Failed to produce message", e);
            throw new RuntimeException("Failed to produce Kafka message", e);
        }
    }

    /**
     * Produce message synchronously (blocking)
     */
    public SendResult<String, byte[]> produceMessageSync(
            String topic,
            String messageKey,
            GenericRecord avroRecord,
            Map<String, String> headers) {

        log.info("Producing Kafka message synchronously to topic: {}", topic);

        try {
            CompletableFuture<SendResult<String, byte[]>> future = produceMessage(
                    topic, messageKey, avroRecord, headers
            );
            SendResult<String, byte[]> result = future.get();
            log.info("Message produced synchronously. Offset: {}",
                    result.getRecordMetadata().offset());
            return result;
        } catch (Exception e) {
            log.error("Failed to produce message synchronously", e);
            throw new RuntimeException("Failed to produce Kafka message synchronously", e);
        }
    }

    /**
     * Produce message to specific partition
     */
    public CompletableFuture<SendResult<String, byte[]>> produceMessageToPartition(
            String topic,
            Integer partition,
            String messageKey,
            GenericRecord avroRecord,
            Map<String, String> headers) {

        log.info("Producing message to topic: {}, partition: {}", topic, partition);

        try {
            byte[] serializedValue = serializeAvroRecord(avroRecord);

            ProducerRecord<String, byte[]> producerRecord = new ProducerRecord<>(
                    topic, partition, messageKey, serializedValue
            );

            // Add headers
            if (headers != null && !headers.isEmpty()) {
                List<Header> headerList = new ArrayList<>();
                headers.forEach((key, value) -> {
                    headerList.add(new RecordHeader(key, value.getBytes(StandardCharsets.UTF_8)));
                    log.debug("Added header: {} = {}", key, value);
                });

                for (Header header : headerList) {
                    producerRecord.headers().add(header);
                }
            }

            return kafkaTemplate.send(producerRecord)
                    .thenApply(result -> {
                        log.info("Message sent to partition: {} at offset: {}",
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                        return result;
                    });
        } catch (Exception e) {
            log.error("Failed to produce message to partition", e);
            throw new RuntimeException("Failed to produce Kafka message to partition", e);
        }
    }

    /**
     * Create headers map
     */
    public Map<String, String> createHeaders(String... keyValuePairs) {
        if (keyValuePairs.length % 2 != 0) {
            throw new IllegalArgumentException("Headers must be in key-value pairs");
        }

        Map<String, String> headers = new java.util.HashMap<>();
        for (int i = 0; i < keyValuePairs.length; i += 2) {
            headers.put(keyValuePairs[i], keyValuePairs[i + 1]);
        }
        return headers;
    }

    /**
     * Create standard headers for test messages
     */
    public Map<String, String> createStandardHeaders(
            String eventType,
            String correlationId) {

        Map<String, String> headers = new java.util.HashMap<>();
        headers.put("event-type", eventType);
        headers.put("correlation-id", correlationId);
        headers.put("timestamp-ms", String.valueOf(System.currentTimeMillis()));
        return headers;
    }

    /**
     * Log message details before sending
     */
    public void logMessageDetails(String topic, String key, GenericRecord record, Map<String, String> headers) {
        try {
            log.info("Message Details:");
            log.info("  Topic: {}", topic);
            log.info("  Key: {}", key);
            log.info("  Record: {}", record);
            if (headers != null) {
                log.info("  Headers:");
                headers.forEach((k, v) -> log.info("    - {}: {}", k, v));
            }
        } catch (Exception e) {
            log.error("Failed to log message details", e);
        }
    }
}