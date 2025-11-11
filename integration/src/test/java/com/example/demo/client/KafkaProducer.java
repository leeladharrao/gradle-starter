package com.example.demo.client;

import com.example.demo.config.ConfigProvider;
import com.example.demo.constants.ApplicationConstants;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.serialization.StringSerializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.Future;

/**
 * Kafka producer for integration tests
 * Handles producing messages to Kafka topics
 */
public class KafkaProducer {
    private static final Logger logger = LoggerFactory.getLogger(KafkaProducer.class);
    private static KafkaProducer instance;
    private Producer<String, String> producer;

    private KafkaProducer() {
        initializeProducer();
    }

    public static synchronized KafkaProducer getInstance() {
        if (instance == null) {
            instance = new KafkaProducer();
        }
        return instance;
    }

    private void initializeProducer() {
        ConfigProvider config = ConfigProvider.getInstance();

        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, config.getKafkaBootstrapServers());
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.ACKS_CONFIG, config.getKafkaProducerAcks());
        props.put(ProducerConfig.RETRIES_CONFIG, config.getKafkaProducerRetries());
        props.put(ProducerConfig.LINGER_MS_CONFIG, ApplicationConstants.KAFKA_PRODUCER_LINGER_MS_DEFAULT);
        props.put(ProducerConfig.BATCH_SIZE_CONFIG, ApplicationConstants.KAFKA_PRODUCER_BATCH_SIZE_DEFAULT);
        props.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, ApplicationConstants.KAFKA_PRODUCER_REQUEST_TIMEOUT_MS_DEFAULT);

        this.producer = new org.apache.kafka.clients.producer.KafkaProducer<>(props);
        logger.info("Kafka producer initialized");
    }

    /**
     * Send a message to a Kafka topic
     */
    public RecordMetadata sendMessage(String topic, String key, String value, Map<String, String> headers) {
        try {
            ProducerRecord<String, String> record = new ProducerRecord<>(topic, key, value);

            // Add headers if provided
            if (headers != null) {
                headers.forEach((k, v) ->
                        record.headers().add(k, v != null ? v.getBytes() : null)
                );
            }

            Future<RecordMetadata> future = producer.send(record);
            RecordMetadata metadata = future.get();

            logger.info("Message sent to topic: {} with key: {} (partition: {}, offset: {})",
                    topic, key, metadata.partition(), metadata.offset());

            return metadata;
        } catch (Exception e) {
            logger.error("Error sending message to Kafka", e);
            throw new RuntimeException("Failed to send Kafka message", e);
        }
    }

    /**
     * Send a message with headers
     */
    public RecordMetadata sendMessage(String topic, String key, String value) {
        return sendMessage(topic, key, value, null);
    }

    /**
     * Send multiple messages
     */
    public List<RecordMetadata> sendMessages(String topic, List<Map<String, Object>> messages) {
        List<RecordMetadata> results = new ArrayList<>();

        for (Map<String, Object> msg : messages) {
            String key = (String) msg.get("key");
            String value = (String) msg.get("value");
            @SuppressWarnings("unchecked")
            Map<String, String> headers = (Map<String, String>) msg.get("headers");

            RecordMetadata metadata = sendMessage(topic, key, value, headers);
            results.add(metadata);
        }

        return results;
    }

    /**
     * Flush pending messages
     */
    public void flush() {
        producer.flush();
        logger.debug("Kafka producer flushed");
    }

    /**
     * Close the producer
     */
    public void close() {
        if (producer != null) {
            producer.close();
            logger.info("Kafka producer closed");
        }
    }
}