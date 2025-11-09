package com.example.demo.kafka;

import com.example.demo.config.IntegrationProperties;
import org.apache.avro.generic.GenericRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Kafka publisher utility used in integration tests.
 *
 * Publishes Avro messages with optional Kafka headers.
 */
@Component
public class KafkaTestPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaTestPublisher.class);

    private final KafkaTemplate<String, GenericRecord> kafkaTemplate;
    private final IntegrationProperties integrationProps;

    @Autowired
    public KafkaTestPublisher(KafkaTemplate<String, GenericRecord> kafkaTemplate,
                              IntegrationProperties integrationProps) {
        this.kafkaTemplate = kafkaTemplate;
        this.integrationProps = integrationProps;
    }

    /**
     * Publish an Avro record to the configured topic.
     *
     * @param record Avro record payload
     * @param headers Optional Kafka headers (key-value pairs)
     */
    public void publish(GenericRecord record, Map<String, String> headers) {
        publish(integrationProps.getKafkaTopic(), record, headers);
    }

    /**
     * Publish an Avro record to a specific topic.
     *
     * @param topic Topic name to publish to
     * @param record Avro record payload
     * @param headers Optional Kafka headers (key-value pairs)
     */
    public void publish(String topic, GenericRecord record, Map<String,String> headers) {
        ProducerRecord<String, GenericRecord> producerRecord = new ProducerRecord<>(topic, record);
        if (headers != null) {
            headers.forEach((k, v) ->
                    producerRecord.headers().add(new RecordHeader(k, v.getBytes(StandardCharsets.UTF_8))));
        }
        log.info("Publishing Avro event to topic [{}]", topic);
        kafkaTemplate.send(producerRecord);
    }

    /**
     * Publish an Avro record without headers.
     */
    public void publish(GenericRecord record) {
        publish(record, null);
    }
}
