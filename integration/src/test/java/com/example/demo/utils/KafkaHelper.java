package com.example.demo.utils;

import com.example.demo.connectors.IKafkaConnector;
import org.apache.avro.generic.GenericRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class KafkaHelper {

    @Autowired
    private IKafkaConnector kafkaConnector;

    public void publishSegmentationEvent(Integer baId, String topic) throws Exception {
        String eventJson = JsonUtil.readJsonFile("src/test/resources/testdata/events/ba_enrollment_events.json");
        GenericRecord eventRecord = (GenericRecord) JsonUtil.parseJson(eventJson);
        String key = String.valueOf(baId);
        kafkaConnector.publishEvent(topic, key, eventRecord);
        LoggerUtil.info("Published segmentation event for BA: " + baId + " to topic: " + topic);
    }
}
