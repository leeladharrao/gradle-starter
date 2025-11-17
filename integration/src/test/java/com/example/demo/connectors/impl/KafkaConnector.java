package com.example.demo.connectors.impl;

import com.example.demo.connectors.IKafkaConnector;
import com.example.demo.exceptions.KafkaPublishException;
import com.example.demo.utils.LoggerUtil;
import org.apache.avro.generic.GenericRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

@Component
public class KafkaConnector implements IKafkaConnector {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public KafkaConnector(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void publishEvent(String topic, String key, GenericRecord event) throws Exception {
        try {
            Message<GenericRecord> message = MessageBuilder
                    .withPayload(event)
                    .setHeader(KafkaHeaders.TOPIC, topic)
                    .setHeader(KafkaHeaders.MESSAGE_KEY, key)
                    .build();

            kafkaTemplate.send(message).get();
            LoggerUtil.info("Event published to topic: {} with key: {}", topic, key);
        } catch (Exception e) {
            LoggerUtil.error("Failed to publish event to Kafka", e);
            throw new KafkaPublishException("Failed to publish event to topic: " + topic, e);
        }
    }

    @Override
    public void publishEvent(String topic, GenericRecord event) throws Exception {
        try {
            Message<GenericRecord> message = MessageBuilder
                    .withPayload(event)
                    .setHeader(KafkaHeaders.TOPIC, topic)
                    .build();

            kafkaTemplate.send(message).get();
            LoggerUtil.info("Event published to topic: {}", topic);
        } catch (Exception e) {
            LoggerUtil.error("Failed to publish event to Kafka", e);
            throw new KafkaPublishException("Failed to publish event to topic: " + topic, e);
        }
    }
}
