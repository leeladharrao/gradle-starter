package com.example.demo.steps;

import com.example.demo.config.CucumberSpringConfig;
import com.example.demo.service.KafkaPublisherService;
import com.example.demo.util.Db2Validator;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;

import java.util.HashMap;
import java.util.Map;

@CucumberContextConfiguration
@ContextConfiguration(classes = CucumberSpringConfig.class)
public class KafkaDb2StepDefinitions {

    @Autowired
    private KafkaPublisherService kafkaPublisherService;

    @Autowired
    private Db2Validator db2Validator;

    private Map<String, String> messageData;
    private String kafkaTopic;
    private String currentTopicKey;
    private String rawJsonMessage;

    @Given("a Kafka message with dynamic values")
    public void aKafkaMessageWithDynamicValues(DataTable dataTable) {
        messageData = dataTable.asMap(String.class, String.class);
    }

    @Given("send message to event:")
    public void sendMessageToEvent(String jsonMessage) {
        // Cucumber Scenario Outline will substitute placeholders in the step text
        // but not in doc strings, so we need to handle it manually
        this.rawJsonMessage = jsonMessage.trim();
    }

    @Given("initialize Kafka topic {string}")
    public void initializeKafkaTopic(String topicKey) {
        this.currentTopicKey = topicKey;
        try {
            kafkaPublisherService.initializeTopic(topicKey);
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize Kafka topic: " + topicKey, e);
        }
    }

    @When("the message is sent to Kafka topic {string}")
    public void theMessageIsSentToKafkaTopic(String topic) {
        this.kafkaTopic = topic;
        try {
            // Build and publish Avro message from data map
            kafkaPublisherService.buildAndPublishAvroMessage(topic, messageData);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send Kafka message", e);
        }
    }

    @When("build payload from JSON and publish to topic {string}")
    public void buildPayloadFromJSONAndPublishToTopic(String topicKey) {
        this.currentTopicKey = topicKey;
        try {
            // Build payload from JSON and publish with default headers
            kafkaPublisherService.buildAndPublishAvroMessage(topicKey, rawJsonMessage);
        } catch (Exception e) {
            throw new RuntimeException("Failed to build and publish message", e);
        }
    }

    @When("build payload from JSON and publish to topic {string} with headers")
    public void buildPayloadFromJSONAndPublishToTopicWithHeaders(String topicKey, DataTable headersTable) {
        this.currentTopicKey = topicKey;
        try {
            // Get headers from table
            Map<String, String> headers = headersTable.asMap(String.class, String.class);
            
            // Build payload from JSON and publish with headers
            kafkaPublisherService.buildAndPublishAvroMessage(topicKey, rawJsonMessage, headers);
        } catch (Exception e) {
            throw new RuntimeException("Failed to build and publish message with headers", e);
        }
    }

    @When("publish raw JSON message to topic {string}")
    public void publishRawJSONMessageToTopic(String topicKey) {
        this.currentTopicKey = topicKey;
        try {
            // Send raw JSON without Avro conversion
            kafkaPublisherService.publishJsonMessage(topicKey, rawJsonMessage);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send raw JSON message", e);
        }
    }

    @When("publish raw JSON message to topic {string} with headers")
    public void publishRawJSONMessageToTopicWithHeaders(String topicKey, DataTable headersTable) {
        this.currentTopicKey = topicKey;
        try {
            // Get headers from table
            Map<String, String> headers = headersTable.asMap(String.class, String.class);
            
            // Send raw JSON with headers
            kafkaPublisherService.publishJsonMessage(topicKey, rawJsonMessage, headers);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send raw JSON message with headers", e);
        }
    }

    @Then("validate the record in DB2 with query {string}")
    public void validateTheRecordInDB2WithQuery(String query) {
        try {
            // Use messageData if available, otherwise create empty map
            Map<String, String> dataToValidate = messageData != null ? messageData : new HashMap<>();
            
            // Execute query and validate results match expected data
            boolean isValid = db2Validator.validateQuery(query, dataToValidate);
            
            if (!isValid) {
                throw new AssertionError("DB2 validation failed for query: " + query);
            }
        } catch (AssertionError e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("DB2 validation failed for query: " + query, e);
        }
    }
}

