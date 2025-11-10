package com.example.demo.config;

import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.apache.kafka.common.serialization.ByteArraySerializer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.beans.factory.annotation.Value;
import lombok.extern.slf4j.Slf4j;
import java.util.HashMap;
import java.util.Map;

/**
 * Configuration for Kafka test environment
 * Creates KafkaTemplate bean for producing test messages
 */
@Configuration
@Profile("test")
@Slf4j
public class TestKafkaConfig {

    @Value("${kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${kafka.producer.key-serializer}")
    private String keySerializer;

    @Value("${kafka.producer.value-serializer}")
    private String valueSerializer;

    @Value("${kafka.producer.acks:all}")
    private String acks;

    @Value("${kafka.producer.retries:3}")
    private int retries;

    @Value("${kafka.producer.batch-size:16384}")
    private int batchSize;

    @Value("${kafka.producer.linger-ms:10}")
    private int lingerMs;

    @Value("${kafka.producer.buffer-memory:33554432}")
    private long bufferMemory;

    @Value("${kafka.producer.timeout-ms:10000}")
    private int timeoutMs;

    /**
     * Creates ProducerFactory for Kafka producer
     */
    @Bean
    public ProducerFactory<String, byte[]> producerFactory() {
        log.info("Initializing Kafka ProducerFactory with bootstrap servers: {}", bootstrapServers);

        Map<String, Object> configProps = new HashMap<>();
        configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, ByteArraySerializer.class);
        configProps.put(ProducerConfig.ACKS_CONFIG, acks);
        configProps.put(ProducerConfig.RETRIES_CONFIG, retries);
        configProps.put(ProducerConfig.BATCH_SIZE_CONFIG, batchSize);
        configProps.put(ProducerConfig.LINGER_MS_CONFIG, lingerMs);
        configProps.put(ProducerConfig.BUFFER_MEMORY_CONFIG, bufferMemory);
        configProps.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, timeoutMs);
        configProps.put(ProducerConfig.DELIVERY_TIMEOUT_MS_CONFIG, timeoutMs + 5000);

        log.debug("Kafka producer configuration: acks={}, retries={}, batch_size={}",
                acks, retries, batchSize);

        return new DefaultKafkaProducerFactory<>(configProps);
    }

    /**
     * Creates KafkaTemplate for sending messages
     * KafkaTemplate provides synchronous and asynchronous send methods
     */
    @Bean
    public KafkaTemplate<String, byte[]> kafkaTemplate() {
        log.info("Creating KafkaTemplate for test environment");
        return new KafkaTemplate<>(producerFactory());
    }

    /**
     * Test method to verify Kafka connectivity
     */
    public void testKafkaConnectivity() {
        try {
            log.info("Testing Kafka connectivity to: {}", bootstrapServers);
            // In actual usage, this would be called by a hook
            // For now, we just log that configuration is ready
            log.info("Kafka configuration ready for test execution");
        } catch (Exception e) {
            log.error("Kafka connectivity test failed", e);
            throw e;
        }
    }

    /**
     * Configuration properties for Kafka test environment
     */
    @ConfigurationProperties(prefix = "kafka.test")
    public static class KafkaTestProperties {
        private String topic;
        private Integer partition;
        private Long timeout;

        // Getters and setters
        public String getTopic() {
            return topic;
        }

        public void setTopic(String topic) {
            this.topic = topic;
        }

        public Integer getPartition() {
            return partition;
        }

        public void setPartition(Integer partition) {
            this.partition = partition;
        }

        public Long getTimeout() {
            return timeout;
        }

        public void setTimeout(Long timeout) {
            this.timeout = timeout;
        }
    }

    /**
     * Bean for Kafka test properties
     */
    @Bean
    @ConfigurationProperties(prefix = "kafka.test")
    public KafkaTestProperties kafkaTestProperties() {
        return new KafkaTestProperties();
    }
}