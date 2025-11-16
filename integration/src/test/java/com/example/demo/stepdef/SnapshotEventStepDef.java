package com.example.demo.stepdef;

import com.example.demo.builder.AccountEventBuilder;
import com.example.demo.builder.CustomerEventBuilder;
import com.example.demo.connectors.IKafkaConnector;
import com.example.demo.context.ScenarioContext;
import com.example.demo.model.event.AccountEvent;
import com.example.demo.model.event.CustomerEvent;
import com.example.demo.utils.JsonUtil;
import com.example.demo.utils.LoggerUtil;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.apache.avro.generic.GenericRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class SnapshotEventStepDef {

    @Autowired
    private ScenarioContext scenarioContext;

    @Autowired
    private IKafkaConnector kafkaConnector;

    @Given("BA with id {int} is expected to be classified into segments {string}")
    public void setBaWithClassifiedSegments(Integer baId, String segmentsString) {
        LoggerUtil.testStep("BA with id " + baId + " is expected to be classified into segments " + segmentsString);

        List<Integer> segments = Arrays.stream(segmentsString.split(","))
                .map(String::trim)
                .map(Integer::parseInt)
                .collect(Collectors.toList());

        scenarioContext.setBaId(baId);
        scenarioContext.setClassifiedSegments(segments);

        LoggerUtil.info("BA ID: {}", baId);
        LoggerUtil.info("Classified segments: {}", segments);
    }

    @Given("the current enrolled offers for BA {int} are retrieved from DB2")
    public void retrieveCurrentEnrolledOffers(Integer baId) throws Exception {
        LoggerUtil.testStep("Current enrolled offers for BA " + baId + " are retrieved from DB2");
        // This will be handled in DatabaseStepDef
        LoggerUtil.info("Placeholder for offer retrieval - will be set by DatabaseStepDef");
    }

    @Given("the segment-to-offer mapping table from Postgres is loaded")
    public void loadSegmentToOfferMappings() throws Exception {
        LoggerUtil.testStep("Segment-to-offer mapping table from Postgres is loaded");
        // This will be handled in OfferStepDef
        LoggerUtil.info("Placeholder for mapping loading - will be set by OfferStepDef");
    }

    @When("a segmentation snapshot event for BA {int} with classifications for segments {string} is published to Kafka topic {string}")
    public void publishSegmentationEvent(Integer baId, String segmentsString, String topic) throws Exception {
        LoggerUtil.testStep("Segmentation snapshot event for BA " + baId + " is published to Kafka topic " + topic);

        String eventJson = JsonUtil.readJsonFile("src/test/resources/testdata/events/ba_enrollment_events.json");
        LoggerUtil.debug("Event JSON: " + eventJson);

        // Parse JSON to GenericRecord (simplified - assumes JSON is already valid)
        GenericRecord eventRecord = (GenericRecord) JsonUtil.parseJson(eventJson);

        String key = String.valueOf(baId);
        kafkaConnector.publishEvent(topic, key, eventRecord);

        LoggerUtil.info("Segmentation event published to topic: {} with key: {}", topic, key);
    }

    @When("the application name application consumes and processes the segmentation event")
    public void applicationConsumesEvent() throws Exception {
        LoggerUtil.testStep("application name application consumes and processes the segmentation event");
        LoggerUtil.info("Waiting for application to consume and process event...");

        // Wait for event processing
        Thread.sleep(2000);

        LoggerUtil.info("Event processing completed");
    }
}