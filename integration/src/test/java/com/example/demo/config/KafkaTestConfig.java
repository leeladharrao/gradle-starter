package com.example.demo.config;

import org.apache.avro.generic.GenericRecord;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * Kafka configuration for integration tests.
 * This configuration is isolated from the main application's Kafka setup.
 */
@Configuration
public class KafkaTestConfig {

    @Value("${spring.kafka.bootstrap-servers:localhost:9092}")
    private String bootstrapServers;

    @Value("${spring.kafka.producer.value-serializer:io.confluent.kafka.serializers.KafkaAvroSerializer}")
    private String valueSerializer;

    @Bean
    public KafkaTemplate<String, GenericRecord> kafkaTemplate() {
        Map<String, Object> configProps = new HashMap<>();
        configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, valueSerializer);
        configProps.put(ProducerConfig.ACKS_CONFIG, "all");
        configProps.put(ProducerConfig.RETRIES_CONFIG, 3);
        configProps.put(ProducerConfig.MAX_IN_FLIGHT_REQUESTS_PER_CONNECTION, 1);
        configProps.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        
        // Schema Registry configuration (if using Confluent serializer)
        String schemaRegistryUrl = System.getProperty("schema.registry.url", 
            System.getenv().getOrDefault("SCHEMA_REGISTRY_URL", "http://localhost:8081"));
        configProps.put("schema.registry.url", schemaRegistryUrl);
        
        return new KafkaTemplate<>(new DefaultKafkaProducerFactory<>(configProps));
    }
}

