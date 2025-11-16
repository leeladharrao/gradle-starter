package com.example.demo.connectors;

import org.apache.avro.generic.GenericRecord;

public interface IKafkaConnector {
    void publishEvent(String topic, String key, GenericRecord event) throws Exception;
    void publishEvent(String topic, GenericRecord event) throws Exception;
}
